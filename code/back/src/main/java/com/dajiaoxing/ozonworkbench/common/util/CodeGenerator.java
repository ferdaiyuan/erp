package com.dajiaoxing.ozonworkbench.common.util;

import java.util.UUID;

/**
 * 编码生成工具类。
 */
public class CodeGenerator {

    /**
     * 生成一个去除短横线的 UUID 字符串，作为编码使用。
     * @return 不带短横线的 UUID 字符串
     */
    public static String generateUuidCode() {
        return UUID.randomUUID().toString().replace("-", "").toUpperCase();
    }
}
