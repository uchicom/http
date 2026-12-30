// (C) 2026 uchicom
package com.uchicom.http;

import java.util.regex.Pattern;

/** 単一のバイト範囲。開始位置と終了位置はともに本文に含まれる。 */
record ByteRange(long start, long end) {
  private static final Pattern SINGLE =
      Pattern.compile("bytes=([0-9]*)-([0-9]*)", Pattern.CASE_INSENSITIVE);

  /** 未対応の単位、複数範囲、不正な書式は無視する。開始位置がファイル長以上なら416を返す。 */
  static ByteRange parse(String header, long length) {
    if (header == null) {
      return null;
    }
    var matcher = SINGLE.matcher(header);
    if (!matcher.matches()) {
      return null;
    }
    String first = matcher.group(1);
    String last = matcher.group(2);
    if (first.isEmpty()) {
      if (last.isEmpty()) {
        return null;
      }
      return new ByteRange(Math.max(0, length - position(last)), length - 1);
    }
    long start = position(first);
    long end = last.isEmpty() ? Long.MAX_VALUE : position(last);
    return end < start ? null : new ByteRange(start, Math.min(end, length - 1));
  }

  private static long position(String digits) {
    try {
      return Long.parseLong(digits);
    } catch (NumberFormatException e) {
      // 数字のみであることは確認済み。longの範囲を超える位置はファイルの末尾より後になる。
      return Long.MAX_VALUE;
    }
  }

  long length() {
    return end - start + 1;
  }
}
