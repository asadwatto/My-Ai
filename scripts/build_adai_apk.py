#!/usr/bin/env python3
"""
AD AI Complete Binary Cloner, Icon Rebrander, DEX Appender & 16KB Signer
"""
import io
import os
import re
import sys
import struct
import shutil
import zipfile
import subprocess
from PIL import Image, ImageDraw, ImageFont

# Android Binary XML (AXML) Chunk Types
RES_XML_TYPE = 0x0003
RES_STRING_POOL_TYPE = 0x0001
RES_XML_RESOURCE_MAP_TYPE = 0x0180
RES_XML_START_NAMESPACE_TYPE = 0x0100
RES_XML_END_NAMESPACE_TYPE = 0x0101
RES_XML_START_ELEMENT_TYPE = 0x0102
RES_XML_END_ELEMENT_TYPE = 0x0103
RES_XML_CDATA_TYPE = 0x0104

# Android Attribute Resource IDs
ATTR_LABEL = 0x01010001
ATTR_ICON = 0x01010002
ATTR_NAME = 0x01010003
ATTR_PERMISSION = 0x01010006
ATTR_SHARED_USER_ID = 0x0101000B
ATTR_EXPORTED = 0x01010010
ATTR_TASK_AFFINITY = 0x01010012
ATTR_AUTHORITIES = 0x01010018
ATTR_TARGET_ACTIVITY = 0x01010202
ATTR_ROUND_ICON = 0x0101052C

# Android TypedValue Data Types
TYPE_REFERENCE = 0x01
TYPE_STRING = 0x03
TYPE_INT_BOOLEAN = 0x12


def log_step(step_no, total, est_sec, msg):
    print("\n============================================================", flush=True)
    print(f"[Step {step_no}/{total} | Est. ~{est_sec}s] {msg}", flush=True)
    print("============================================================", flush=True)


def run_cmd(cmd, capture=False):
    print(">>", " ".join(cmd), flush=True)
    if capture:
        return subprocess.check_output(cmd, text=True, errors="ignore")
    subprocess.check_call(cmd)


def parse_string_pool(chunk_bytes):
    _, hdr_size, total_size, str_cnt, style_cnt, flags, str_start, _ = struct.unpack_from(
        "<HHIIIIII", chunk_bytes, 0
    )
    is_utf8 = (flags & 0x100) != 0
    offsets = [struct.unpack_from("<I", chunk_bytes, 28 + i * 4)[0] for i in range(str_cnt)]
    strings = []
    for off in offsets:
        pos = str_start + off
        if is_utf8:
            c_len = chunk_bytes[pos]
            pos += 1
            if c_len & 0x80:
                pos += 1
            b_len = chunk_bytes[pos]
            pos += 1
            if b_len & 0x80:
                b_len = ((b_len & 0x7F) << 8) | chunk_bytes[pos]
                pos += 1
            strings.append(chunk_bytes[pos:pos + b_len].decode("utf-8", errors="replace"))
        else:
            u_len = struct.unpack_from("<H", chunk_bytes, pos)[0]
            pos += 2
            if u_len & 0x8000:
                u_len = ((u_len & 0x7FFF) << 16) | struct.unpack_from("<H", chunk_bytes, pos)[0]
                pos += 2
            strings.append(chunk_bytes[pos:pos + u_len * 2].decode("utf-16le", errors="replace"))
    return strings


def build_utf16_string_pool(strings):
    encoded_blobs = []
    offsets = []
    cur_off = 0
    for s in strings:
        raw = s.encode("utf-16le")
        u_len = len(s)
        if u_len < 0x8000:
            hdr = struct.pack("<H", u_len)
        else:
            hdr = struct.pack("<HH", 0x8000 | (u_len >> 16), u_len & 0xFFFF)
        blob = hdr + raw + b"\x00\x00"
        offsets.append(cur_off)
        encoded_blobs.append(blob)
        cur_off += len(blob)

    str_data = b"".join(encoded_blobs)
    while len(str_data) % 4 != 0:
        str_data += b"\x00"

    str_cnt = len(strings)
    str_start = 28 + str_cnt * 4
    total_size = str_start + len(str_data)
    header = struct.pack(
        "<HHIIIIII",
        RES_STRING_POOL_TYPE,
        28,
        total_size,
        str_cnt,
        0,
        0,
        str_start,
        0,
    )
    off_table = b"".join(struct.pack("<I", o) for o in offsets)
    return header + off_table + str_data


def _shift_idx(val, k):
    return (val + 1) if val >= k else val


def shift_xml_chunks_string_refs(other_chunks, k):
    for c_type, chunk in other_chunks:
        if c_type in (RES_XML_START_NAMESPACE_TYPE, RES_XML_END_NAMESPACE_TYPE, RES_XML_END_ELEMENT_TYPE):
            for off in (12, 16, 20):
                v = struct.unpack_from("<i", chunk, off)[0]
                struct.pack_into("<i", chunk, off, _shift_idx(v, k))
        elif c_type == RES_XML_CDATA_TYPE:
            for off in (12, 16):
                v = struct.unpack_from("<i", chunk, off)[0]
                struct.pack_into("<i", chunk, off, _shift_idx(v, k))
        elif c_type == RES_XML_START_ELEMENT_TYPE:
            for off in (12, 16, 20):
                v = struct.unpack_from("<i", chunk, off)[0]
                struct.pack_into("<i", chunk, off, _shift_idx(v, k))
            attr_cnt = struct.unpack_from("<H", chunk, 28)[0]
            for a in range(attr_cnt):
                a_off = 36 + a * 20
                a_ns, a_name, a_raw, t_sz, t_r0, a_dtype, a_data = struct.unpack_from("<iiiHBBI", chunk, a_off)
                a_ns = _shift_idx(a_ns, k)
                a_name = _shift_idx(a_name, k)
                a_raw = _shift_idx(a_raw, k)
                if a_dtype == TYPE_STRING and a_data >= k:
                    a_data += 1
                struct.pack_into("<iiiHBBI", chunk, a_off, a_ns, a_name, a_raw, t_sz, t_r0, a_dtype, a_data)


def patch_binary_manifest(axml_bytes, new_app_name, new_pkg, clone_pkg):
    pos = 8
    strings = []
    res_map = []
    other_chunks = []

    while pos < len(axml_bytes):
        c_type, c_hdr, c_size = struct.unpack_from("<HHI", axml_bytes, pos)
        chunk = axml_bytes[pos:pos + c_size]
        if c_type == RES_STRING_POOL_TYPE:
            strings = parse_string_pool(chunk)
        elif c_type == RES_XML_RESOURCE_MAP_TYPE:
            cnt = (c_size - 8) // 4
            res_map = list(struct.unpack_from(f"<{cnt}I", chunk, 8))
        else:
            other_chunks.append((c_type, bytearray(chunk)))
        pos += c_size

    def ensure_str(val):
        for idx in range(len(res_map), len(strings)):
            if strings[idx] == val:
                return idx
        strings.append(val)
        return len(strings) - 1

    def ensure_attr_idx(res_id, attr_name):
        for i, rid in enumerate(res_map):
            if rid == res_id:
                return i
        k = len(res_map)
        res_map.append(res_id)
        strings.insert(k, attr_name)
        shift_xml_chunks_string_refs(other_chunks, k)
        return k

    idx_label = ensure_attr_idx(ATTR_LABEL, "label")
    idx_name = ensure_attr_idx(ATTR_NAME, "name")
    idx_exported = ensure_attr_idx(ATTR_EXPORTED, "exported")
    idx_authorities = ensure_attr_idx(ATTR_AUTHORITIES, "authorities")

    android_ns_uri = "http://schemas.android.com/apk/res/android"
    android_ns_idx = strings.index(android_ns_uri) if android_ns_uri in strings else ensure_str(android_ns_uri)

    orig_pkg = "com.facebook.stella"
    declared_perms = set()
    app_icon_ids = set()
    launcher_chunk_indices = set()
    has_ad_provider = False

    cur_act_chunk_idx = None
    for idx_c, (c_type, chunk) in enumerate(other_chunks):
        if c_type == RES_XML_START_ELEMENT_TYPE:
            el_idx = struct.unpack_from("<i", chunk, 20)[0]
            el_name = strings[el_idx] if 0 <= el_idx < len(strings) else ""
            attr_cnt = struct.unpack_from("<H", chunk, 28)[0]

            if el_name in ("activity", "activity-alias"):
                cur_act_chunk_idx = idx_c

            for a in range(attr_cnt):
                a_off = 36 + a * 20
                a_ns, a_name, a_raw, _, _, a_dtype, a_data = struct.unpack_from("<iiiHBBI", chunk, a_off)
                attr_rid = res_map[a_name] if 0 <= a_name < len(res_map) else 0
                attr_sname = strings[a_name] if 0 <= a_name < len(strings) else ""

                s_val = None
                if a_dtype == TYPE_STRING and 0 <= a_data < len(strings):
                    s_val = strings[a_data]
                elif 0 <= a_raw < len(strings):
                    s_val = strings[a_raw]

                if el_name == "manifest" and a_ns == -1 and attr_sname == "package" and s_val:
                    orig_pkg = s_val
                elif el_name == "permission" and attr_rid == ATTR_NAME and s_val:
                    declared_perms.add(s_val)
                elif el_name == "provider" and attr_rid == ATTR_NAME and s_val == "com.ad.mod.AdInitProvider":
                    has_ad_provider = True
                elif el_name in ("application", "activity", "activity-alias") and attr_rid in (ATTR_ICON, ATTR_ROUND_ICON) and a_dtype == TYPE_REFERENCE:
                    app_icon_ids.add(a_data)
                elif el_name == "category" and attr_rid == ATTR_NAME and s_val == "android.intent.category.LAUNCHER":
                    if cur_act_chunk_idx is not None:
                        launcher_chunk_indices.add(cur_act_chunk_idx)

        elif c_type == RES_XML_END_ELEMENT_TYPE:
            el_idx = struct.unpack_from("<i", chunk, 20)[0]
            el_name = strings[el_idx] if 0 <= el_idx < len(strings) else ""
            if el_name in ("activity", "activity-alias"):
                cur_act_chunk_idx = None

    target_pkg = new_pkg if clone_pkg else orig_pkg
    perm_map = {}
    if clone_pkg:
        for p in declared_perms:
            if orig_pkg in p:
                perm_map[p] = p.replace(orig_pkg, target_pkg)
            else:
                perm_map[p] = target_pkg + ".perm." + p

    app_label_idx = ensure_str(new_app_name)
    component_tags = {"application", "activity", "activity-alias", "service", "receiver", "provider"}

    rebuilt_xml_chunks = []
    injected_provider = has_ad_provider

    for idx_c, (c_type, chunk) in enumerate(other_chunks):
        if c_type == RES_XML_START_ELEMENT_TYPE:
            el_idx = struct.unpack_from("<i", chunk, 20)[0]
            el_name = strings[el_idx] if 0 <= el_idx < len(strings) else ""
            attr_cnt = struct.unpack_from("<H", chunk, 28)[0]

            attrs = []
            has_label = False
            is_launcher_act = idx_c in launcher_chunk_indices

            for a in range(attr_cnt):
                a_off = 36 + a * 20
                a_ns, a_name, a_raw, t_sz, t_r0, a_dtype, a_data = struct.unpack_from("<iiiHBBI", chunk, a_off)
                attr_rid = res_map[a_name] if 0 <= a_name < len(res_map) else 0
                attr_sname = strings[a_name] if 0 <= a_name < len(strings) else ""

                if clone_pkg and el_name == "manifest" and attr_rid == ATTR_SHARED_USER_ID:
                    continue

                cur_str = None
                if a_dtype == TYPE_STRING and 0 <= a_data < len(strings):
                    cur_str = strings[a_data]
                elif 0 <= a_raw < len(strings):
                    cur_str = strings[a_raw]

                if el_name in component_tags and attr_rid in (ATTR_NAME, ATTR_TARGET_ACTIVITY) and cur_str:
                    if cur_str.startswith("."):
                        s_i = ensure_str(orig_pkg + cur_str)
                        a_raw, a_dtype, a_data = s_i, TYPE_STRING, s_i
                    elif "." not in cur_str:
                        s_i = ensure_str(orig_pkg + "." + cur_str)
                        a_raw, a_dtype, a_data = s_i, TYPE_STRING, s_i

                if clone_pkg:
                    if el_name == "manifest" and a_ns == -1 and attr_sname == "package":
                        s_i = ensure_str(target_pkg)
                        a_raw, a_dtype, a_data = s_i, TYPE_STRING, s_i
                    elif el_name == "provider" and attr_rid == ATTR_AUTHORITIES and cur_str:
                        new_segs = []
                        for seg in cur_str.split(";"):
                            seg = seg.strip()
                            if not seg:
                                continue
                            if orig_pkg in seg:
                                new_segs.append(seg.replace(orig_pkg, target_pkg))
                            else:
                                new_segs.append(target_pkg + "." + seg)
                        s_i = ensure_str(";".join(new_segs))
                        a_raw, a_dtype, a_data = s_i, TYPE_STRING, s_i
                    elif cur_str and cur_str in perm_map and (
                        attr_rid == ATTR_PERMISSION
                        or el_name in ("permission", "uses-permission", "uses-permission-sdk-23")
                    ):
                        s_i = ensure_str(perm_map[cur_str])
                        a_raw, a_dtype, a_data = s_i, TYPE_STRING, s_i
                    elif cur_str and orig_pkg in cur_str and (
                        attr_rid in (ATTR_TASK_AFFINITY, ATTR_PERMISSION)
                        or el_name in ("permission", "uses-permission", "uses-permission-sdk-23")
                    ):
                        s_i = ensure_str(cur_str.replace(orig_pkg, target_pkg))
                        a_raw, a_dtype, a_data = s_i, TYPE_STRING, s_i

                if (el_name == "application" or is_launcher_act) and attr_rid == ATTR_LABEL:
                    has_label = True
                    a_raw, a_dtype, a_data = app_label_idx, TYPE_STRING, app_label_idx

                attrs.append([a_ns, a_name, a_raw, t_sz, t_r0, a_dtype, a_data])

            if el_name == "application" and not has_label:
                attrs.append([android_ns_idx, idx_label, app_label_idx, 8, 0, TYPE_STRING, app_label_idx])
                attrs.sort(key=lambda x: res_map[x[1]] if (x[0] == android_ns_idx and 0 <= x[1] < len(res_map)) else 0x7FFFFFFF)

            new_chunk_size = 36 + len(attrs) * 20
            new_hdr = bytearray(chunk[:36])
            struct.pack_into("<I", new_hdr, 4, new_chunk_size)
            struct.pack_into("<H", new_hdr, 28, len(attrs))
            attr_bytes = b"".join(struct.pack("<iiiHBBI", *at) for at in attrs)
            rebuilt_xml_chunks.append(bytes(new_hdr) + attr_bytes)

        elif c_type == RES_XML_END_ELEMENT_TYPE:
            el_idx = struct.unpack_from("<i", chunk, 20)[0]
            el_name = strings[el_idx] if 0 <= el_idx < len(strings) else ""

            if el_name == "application" and not injected_provider:
                injected_provider = True
                prov_tag_idx = ensure_str("provider")
                prov_cls_idx = ensure_str("com.ad.mod.AdInitProvider")
                prov_auth_idx = ensure_str(target_pkg + ".adai.initprovider")

                p_attrs = [
                    [android_ns_idx, idx_name, prov_cls_idx, 8, 0, TYPE_STRING, prov_cls_idx],
                    [android_ns_idx, idx_exported, -1, 8, 0, TYPE_INT_BOOLEAN, 0],
                    [android_ns_idx, idx_authorities, prov_auth_idx, 8, 0, TYPE_STRING, prov_auth_idx],
                ]
                p_attrs.sort(key=lambda x: res_map[x[1]] if 0 <= x[1] < len(res_map) else 0x7FFFFFFF)

                p_start_size = 36 + len(p_attrs) * 20
                p_start = struct.pack(
                    "<HHIIiiiHHHHHH",
                    RES_XML_START_ELEMENT_TYPE, 16, p_start_size, 1, -1,
                    -1, prov_tag_idx, 20, 20, len(p_attrs), 0, 0, 0
                ) + b"".join(struct.pack("<iiiHBBI", *pa) for pa in p_attrs)

                p_end = struct.pack(
                    "<HHIIiii",
                    RES_XML_END_ELEMENT_TYPE, 16, 24, 1, -1,
                    -1, prov_tag_idx
                )
                rebuilt_xml_chunks.append(p_start)
                rebuilt_xml_chunks.append(p_end)

            rebuilt_xml_chunks.append(bytes(chunk))
        else:
            rebuilt_xml_chunks.append(bytes(chunk))

    new_sp = build_utf16_string_pool(strings)
    new_rm = struct.pack("<HHI", RES_XML_RESOURCE_MAP_TYPE, 8, 8 + len(res_map) * 4) + b"".join(
        struct.pack("<I", r) for r in res_map
    )
    body = new_sp + new_rm + b"".join(rebuilt_xml_chunks)
    file_hdr = struct.pack("<HHI", RES_XML_TYPE, 8, 8 + len(body))
    return file_hdr + body, app_icon_ids


def render_adai_icon_bytes(size_px, fmt="PNG", foreground_only=False, bg_only=False):
    img = Image.new("RGBA", (size_px, size_px), (10, 18, 38, 255) if bg_only else (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)

    if bg_only:
        buf = io.BytesIO()
        img.save(buf, format=fmt)
        return buf.getvalue()

    if not foreground_only:
        pad = max(2, size_px // 18)
        radius = size_px // 4
        draw.rounded_rectangle(
            [pad, pad, size_px - pad, size_px - pad],
            radius=radius,
            fill=(10, 18, 38, 255),
            outline=(0, 212, 255, 255),
            width=max(2, size_px // 24),
        )
        inner_pad = size_px // 7
        draw.rounded_rectangle(
            [inner_pad, inner_pad, size_px - inner_pad, size_px - inner_pad],
            radius=max(4, radius - 6),
            outline=(30, 142, 62, 220),
            width=max(1, size_px // 48),
        )
        scale, y_top, y_bot = 1.0, 0.19, 0.60
    else:
        ring_pad = int(size_px * 0.22)
        draw.rounded_rectangle(
            [ring_pad, ring_pad, size_px - ring_pad, size_px - ring_pad],
            radius=max(6, size_px // 7),
            fill=(10, 18, 38, 240),
            outline=(0, 212, 255, 255),
            width=max(2, size_px // 32),
        )
        scale, y_top, y_bot = 0.66, 0.29, 0.56

    font_big, font_sub = None, None
    for ttf in (
        "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf",
        "/usr/share/fonts/truetype/liberation/LiberationSans-Bold.ttf",
    ):
        if os.path.exists(ttf):
            font_big = ImageFont.truetype(ttf, max(10, int(size_px * 0.35 * scale)))
            font_sub = ImageFont.truetype(ttf, max(8, int(size_px * 0.18 * scale)))
            break
    if font_big is None:
        font_big = ImageFont.load_default()
        font_sub = ImageFont.load_default()

    b1 = draw.textbbox((0, 0), "AD", font=font_big)
    w1 = b1[2] - b1[0]
    draw.text(((size_px - w1) / 2, size_px * y_top), "AD", fill=(255, 255, 255, 255), font=font_big)

    b2 = draw.textbbox((0, 0), "AI", font=font_sub)
    w2 = b2[2] - b2[0]
    draw.text(((size_px - w2) / 2, size_px * y_bot), "AI", fill=(0, 225, 255, 255), font=font_sub)

    buf = io.BytesIO()
    img.save(buf, format=fmt)
    return buf.getvalue()


def compile_vector_drawable_axml(aapt2_bin, work_dir, is_bg=False):
    # Pure-Python AXML builder for VectorDrawable (guarantees non-stripped attributes across all Android versions)
    res_ids = [
        0x01010155,  # 0: height
        0x01010159,  # 1: width
        0x01010402,  # 2: viewportWidth
        0x01010403,  # 3: viewportHeight
        0x01010404,  # 4: fillColor
        0x01010405,  # 5: pathData
        0x01010406,  # 6: strokeColor
        0x01010407,  # 7: strokeWidth
    ]
    strings = [
        "height", "width", "viewportWidth", "viewportHeight",
        "fillColor", "pathData", "strokeColor", "strokeWidth",
        "android", "http://schemas.android.com/apk/res/android",
        "vector", "path",
    ]
    ns_prefix_idx = 8
    ns_uri_idx = 9
    vec_tag_idx = 10
    path_tag_idx = 11

    def add_str(s):
        if s in strings:
            return strings.index(s)
        strings.append(s)
        return len(strings) - 1

    def f2u32(val):
        return struct.unpack("<I", struct.pack("<f", float(val)))[0]

    dim_108dp = (108 << 8) | 1
    vp_108 = f2u32(108.0)

    if is_bg:
        path_specs = [
            [(4, -1, 0x1C, 0xFF0A1226), (5, add_str("M0,0h108v108h-108z"), 0x03, None)],
        ]
    else:
        path_specs = [
            [
                (4, -1, 0x1C, 0xFF0A1226),
                (5, add_str("M30,22 L78,22 A8,8 0 0,1 86,30 L86,78 A8,8 0 0,1 78,86 L30,86 A8,8 0 0,1 22,78 L22,30 A8,8 0 0,1 30,22 Z"), 0x03, None),
                (6, -1, 0x1C, 0xFF00D4FF),
                (7, -1, 0x04, f2u32(2.8)),
            ],
            [
                (4, -1, 0x1C, 0xFFFFFFFF),
                (5, add_str("M40,32 L45,32 L52,56 L47.2,56 L45.6,50.5 L39.4,50.5 L37.8,56 L33,56 Z M40.5,46.5 L44.5,46.5 L42.5,38.8 Z"), 0x03, None),
            ],
            [
                (4, -1, 0x1C, 0xFFFFFFFF),
                (5, add_str("M55,32 L64.5,32 A9.5,12 0 0,1 64.5,56 L55,56 Z M59.5,36.2 L59.5,51.8 L64,51.8 A5.2,7.8 0 0,0 64,36.2 Z"), 0x03, None),
            ],
            [
                (4, -1, 0x1C, 0xFF00E1FF),
                (5, add_str("M45,62 L48.4,62 L53,76 L49.8,76 L48.8,72.8 L44.6,72.8 L43.6,76 L40.4,76 Z M45.3,70 L48.1,70 L46.7,65.4 Z"), 0x03, None),
            ],
            [
                (4, -1, 0x1C, 0xFF00E1FF),
                (5, add_str("M56,62 L66,62 L66,64.8 L62.6,64.8 L62.6,73.2 L66,73.2 L66,76 L56,76 L56,73.2 L59.4,73.2 L59.4,64.8 L56,64.8 Z"), 0x03, None),
            ],
        ]

    def make_start_el(tag_idx, attr_list, line_no):
        attr_bytes = b""
        for a_idx, raw_str, dtype, data_val in attr_list:
            actual_data = raw_str if dtype == 0x03 else data_val
            attr_bytes += struct.pack("<iiiHBBI", ns_uri_idx, a_idx, raw_str, 8, 0, dtype, actual_data)
        c_size = 36 + len(attr_list) * 20
        hdr = struct.pack(
            "<HHIIiiiHHHHHH",
            RES_XML_START_ELEMENT_TYPE, 16, c_size, line_no, -1,
            -1, tag_idx, 20, 20, len(attr_list), 0, 0, 0
        )
        return hdr + attr_bytes

    def make_end_el(tag_idx, line_no):
        return struct.pack("<HHIIiii", RES_XML_END_ELEMENT_TYPE, 16, 24, line_no, -1, -1, tag_idx)

    xml_chunks = []
    xml_chunks.append(struct.pack("<HHIIiii", RES_XML_START_NAMESPACE_TYPE, 16, 24, 1, -1, ns_prefix_idx, ns_uri_idx))
    vec_attrs = [
        (0, -1, 0x05, dim_108dp),
        (1, -1, 0x05, dim_108dp),
        (2, -1, 0x04, vp_108),
        (3, -1, 0x04, vp_108),
    ]
    xml_chunks.append(make_start_el(vec_tag_idx, vec_attrs, 2))
    ln = 3
    for p_attrs in path_specs:
        xml_chunks.append(make_start_el(path_tag_idx, p_attrs, ln))
        xml_chunks.append(make_end_el(path_tag_idx, ln))
        ln += 1
    xml_chunks.append(make_end_el(vec_tag_idx, ln))
    xml_chunks.append(struct.pack("<HHIIiii", RES_XML_END_NAMESPACE_TYPE, 16, 24, ln + 1, -1, ns_prefix_idx, ns_uri_idx))

    sp_chunk = build_utf16_string_pool(strings)
    rm_chunk = struct.pack("<HHI", RES_XML_RESOURCE_MAP_TYPE, 8, 8 + len(res_ids) * 4) + b"".join(
        struct.pack("<I", r) for r in res_ids
    )
    body = sp_chunk + rm_chunk + b"".join(xml_chunks)
    return struct.pack("<HHI", RES_XML_TYPE, 8, 8 + len(body)) + body


def discover_all_icon_replacements(aapt2_bin, orig_apk, app_icon_ids):
    full_raster, fg_raster, bg_raster, fg_xml, bg_xml = set(), set(), set(), set(), set()

    badging = run_cmd([aapt2_bin, "dump", "badging", orig_apk], capture=True)
    adaptive_xml_candidates = set()
    for m in re.finditer(r"application-icon-\d+:'([^']+)'", badging):
        p = m.group(1)
        if p.lower().endswith((".png", ".webp")):
            full_raster.add(p)
        elif p.lower().endswith(".xml"):
            adaptive_xml_candidates.add(p)

    res_dump = run_cmd([aapt2_bin, "dump", "resources", orig_apk], capture=True)
    res_id_to_files = {}
    cur_rid = None
    for line in res_dump.splitlines():
        m_res = re.match(r"^\s*resource\s+(0x[0-9a-fA-F]+)\s+", line)
        if m_res:
            cur_rid = int(m_res.group(1), 16)
            res_id_to_files.setdefault(cur_rid, [])
            continue
        if cur_rid is not None and "(file)" in line:
            m_f = re.search(r"\(file\)\s+(res/[^\s]+)", line)
            if m_f:
                res_id_to_files[cur_rid].append(m_f.group(1))

    for rid in app_icon_ids:
        for fp in res_id_to_files.get(rid, []):
            if fp.lower().endswith((".png", ".webp")):
                full_raster.add(fp)
            elif fp.lower().endswith(".xml"):
                adaptive_xml_candidates.add(fp)

    for axml_path in list(adaptive_xml_candidates):
        try:
            xtree = run_cmd([aapt2_bin, "dump", "xmltree", orig_apk, "--file", axml_path], capture=True)
        except Exception:
            continue
        if "E: adaptive-icon" in xtree:
            cur_tag = None
            for line in xtree.splitlines():
                s = line.lstrip()
                if s.startswith("E: "):
                    cur_tag = s.split()[1]
                elif "android:drawable(" in s and "@0x" in s:
                    m_id = re.search(r"@(0x[0-9a-fA-F]+)", s)
                    if m_id:
                        d_rid = int(m_id.group(1), 16)
                        for df in res_id_to_files.get(d_rid, []):
                            if cur_tag == "background":
                                if df.lower().endswith((".png", ".webp")):
                                    bg_raster.add(df)
                                elif df.lower().endswith(".xml"):
                                    bg_xml.add(df)
                            elif cur_tag in ("foreground", "monochrome"):
                                if df.lower().endswith((".png", ".webp")):
                                    fg_raster.add(df)
                                elif df.lower().endswith(".xml"):
                                    fg_xml.add(df)
        elif "E: vector" in xtree:
            fg_xml.add(axml_path)

    with zipfile.ZipFile(orig_apk, "r") as zf:
        for name in zf.namelist():
            low = name.lower()
            if low.startswith("res/") and low.endswith((".png", ".webp")):
                base = os.path.basename(low)
                if "ic_launcher" in base or "launcher_icon" in base:
                    if "foreground" in base or "_fg" in base:
                        fg_raster.add(name)
                    elif "background" in base or "_bg" in base:
                        bg_raster.add(name)
                    else:
                        full_raster.add(name)

    full_raster -= (fg_raster | bg_raster)
    return full_raster, fg_raster, bg_raster, fg_xml, bg_xml


def build_single_variant(orig_apk, mod_dex, out_apk, app_name, new_pkg, clone_pkg, bt_dir, ks_path):
    work = "/tmp/adai_build_work"
    shutil.rmtree(work, ignore_errors=True)
    os.makedirs(work, exist_ok=True)

    aapt2_bin = os.path.join(bt_dir, "aapt2")
    zipalign_bin = os.path.join(bt_dir, "zipalign")
    apksigner_bin = os.path.join(bt_dir, "apksigner")

    with zipfile.ZipFile(orig_apk, "r") as zin:
        orig_manifest = zin.read("AndroidManifest.xml")

    patched_manifest, app_icon_ids = patch_binary_manifest(
        orig_manifest,
        new_app_name=app_name,
        new_pkg=new_pkg,
        clone_pkg=clone_pkg,
    )

    full_raster, fg_raster, bg_raster, fg_xml, bg_xml = discover_all_icon_replacements(
        aapt2_bin, orig_apk, app_icon_ids
    )
    print(
        f"Icon targets -> full_raster:{len(full_raster)}, fg_raster:{len(fg_raster)}, "
        f"bg_raster:{len(bg_raster)}, fg_xml:{len(fg_xml)}, bg_xml:{len(bg_xml)}",
        flush=True,
    )

    vec_fg_bytes = compile_vector_drawable_axml(aapt2_bin, work, is_bg=False) if fg_xml else None
    vec_bg_bytes = compile_vector_drawable_axml(aapt2_bin, work, is_bg=True) if bg_xml else None

    unsigned_apk = os.path.join(work, "unsigned.apk")
    sig_re = re.compile(r"^META-INF/.*\.(SF|RSA|DSA|EC|MF)$", re.IGNORECASE)

    with zipfile.ZipFile(orig_apk, "r") as zin:
        old_mod_dexes = set()
        for n in zin.namelist():
            if re.match(r"^classes(\d*)\.dex$", n):
                if b"Lcom/ad/mod/AdInitProvider;" in zin.read(n):
                    old_mod_dexes.add(n)
        dex_nums = [
            1 if m.group(1) == "" else int(m.group(1))
            for n in zin.namelist()
            if n not in old_mod_dexes
            for m in [re.match(r"^classes(\d*)\.dex$", n)]
            if m
        ]
        next_dex_name = f"classes{max(dex_nums) + 1}.dex"

        with zipfile.ZipFile(unsigned_apk, "w") as zout:
            for info in zin.infolist():
                fn = info.filename
                if (
                    sig_re.match(fn)
                    or fn == "META-INF/MANIFEST.MF"
                    or fn == "check_contents"
                    or fn.endswith("/check_contents")
                    or fn in old_mod_dexes
                ):
                    continue

                ni = zipfile.ZipInfo(filename=fn, date_time=info.date_time)
                ni.external_attr = info.external_attr
                ni.compress_type = zipfile.ZIP_STORED if fn == "resources.arsc" else info.compress_type

                if fn == "AndroidManifest.xml":
                    zout.writestr(ni, patched_manifest)
                elif fn in fg_xml and vec_fg_bytes:
                    zout.writestr(ni, vec_fg_bytes)
                elif fn in bg_xml and vec_bg_bytes:
                    zout.writestr(ni, vec_bg_bytes)
                elif fn in (full_raster | fg_raster | bg_raster):
                    raw_orig = zin.read(fn)
                    try:
                        im = Image.open(io.BytesIO(raw_orig))
                        sz = max(48, im.size[0])
                        fmt = "WEBP" if fn.lower().endswith(".webp") else "PNG"
                        rep = render_adai_icon_bytes(
                            sz,
                            fmt=fmt,
                            foreground_only=(fn in fg_raster),
                            bg_only=(fn in bg_raster),
                        )
                        zout.writestr(ni, rep)
                    except Exception:
                        zout.writestr(ni, raw_orig)
                else:
                    zout.writestr(ni, zin.read(fn))

            mod_info = zipfile.ZipInfo(filename=next_dex_name)
            mod_info.compress_type = zipfile.ZIP_STORED
            with open(mod_dex, "rb") as mf:
                zout.writestr(mod_info, mf.read())

    aligned_apk = os.path.join(work, "aligned.apk")
    align_res = subprocess.run([zipalign_bin, "-P", "16", "-f", "4", unsigned_apk, aligned_apk])
    if align_res.returncode != 0:
        run_cmd([zipalign_bin, "-f", "-p", "4", unsigned_apk, aligned_apk])

    run_cmd([
        apksigner_bin, "sign",
        "--v1-signing-enabled", "true",
        "--v2-signing-enabled", "true",
        "--v3-signing-enabled", "true",
        "--ks", ks_path,
        "--ks-pass", "pass:android",
        "--key-pass", "pass:android",
        "--out", out_apk,
        aligned_apk,
    ])

    verify_info = run_cmd([aapt2_bin, "dump", "badging", out_apk], capture=True)
    first_lines = "\n".join(verify_info.splitlines()[:5])
    print(f"VERIFIED APK BADGING:\n{first_lines}\nREADY -> {out_apk}", flush=True)


def main():
    orig_apk, dex_v1, dex_v2, out_dir, bt_dir, ks_path = sys.argv[1:7]
    os.makedirs(out_dir, exist_ok=True)

    log_step(4, 6, 35, "Building AD AI Version 1 (Clean & Fast - Cloned Package com.adaiapps.stelv1)")
    build_single_variant(
        orig_apk, dex_v1,
        os.path.join(out_dir, "AD_AI_V1_Clean_Cloned_Signed.apk"),
        app_name="AD AI",
        new_pkg="com.adaiapps.stelv1",
        clone_pkg=True,
        bt_dir=bt_dir,
        ks_path=ks_path,
    )

    log_step(5, 6, 35, "Building AD AI Version 2 (Ultra-Auto - Cloned Package com.adaiapps.stelv2)")
    build_single_variant(
        orig_apk, dex_v2,
        os.path.join(out_dir, "AD_AI_V2_Ultra_Cloned_Signed.apk"),
        app_name="AD AI",
        new_pkg="com.adaiapps.stelv2",
        clone_pkg=True,
        bt_dir=bt_dir,
        ks_path=ks_path,
    )



if __name__ == "__main__":
    main()
