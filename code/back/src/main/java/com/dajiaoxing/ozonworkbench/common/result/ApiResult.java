package com.dajiaoxing.ozonworkbench.common.result;

/**
 * 通用接口返回体。
 *
 * @param success 是否成功
 * @param message 返回消息
 * @param data 返回数据
 * @param <T> 数据类型
 */
public record ApiResult<T>(boolean success, String message, T data) {

    /**
     * 构造成功返回结果。
     *
     * @param data 返回数据
     * @param <T> 数据类型
     * @return 成功返回体
     */
    public static <T> ApiResult<T> ok(T data) {
        return new ApiResult<>(true, "ok", data);
    }

    /**
     * 构造失败返回结果。
     *
     * @param message 失败消息
     * @param <T> 数据类型
     * @return 失败返回体
     */
    public static <T> ApiResult<T> fail(String message) {
        return new ApiResult<>(false, message, null);
    }
}
