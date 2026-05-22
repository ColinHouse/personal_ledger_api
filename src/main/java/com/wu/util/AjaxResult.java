package com.wu.util;

import lombok.Data;

/*
* 核心思想：静态工厂方法 (Static Factory Method)
* 构造函数没有“名字”：
* 构造函数永远叫 AjaxResult()。如果你想表达“这是一个成功的响应”和“这是一个失败的响应”，你只能靠传入不同的参数来区分。
* new AjaxResult(200, "ok", data) —— 读代码的人得反应半天：200 是啥？
* AjaxResult.success(data) —— 见字如面，代码自己会说话。
*
* 强制约束（也就是你说的状态机）：
* 如果开放构造器，新来的同事可能会写出 new AjaxResult(200, "失败了", null) 这种自相矛盾的代码。
* 私有化构造器后，你只能走我给定的 success() 或 error() 模板。你没得选，所以你没机会犯错。
*
* 单例与性能：
* 对于 success() 这种不带数据的响应，其实全局只需要一个对象就够了。如果用静态工厂，我可以在内部偷偷缓存一个单例返回给你，而不需要每次都浪费内存去 new。
* */

@Data
public class AjaxResult<T> {

    private Integer code;
    private String msg;
    private T data;

    // 私有化构造方法，强制别人用静态方法创建对象
    private AjaxResult() {}

    private AjaxResult(Integer code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    // 因为是静态方法，所以不论类是否存在，这个方法都会一直存在，所以必须表明类型<T>
    // 1. 成功且带有数据
    public static <T> AjaxResult<T> success(T data) {
        return new AjaxResult<>(ErrorEnum.SUCCESS.getCode(), ErrorEnum.SUCCESS.getMessage(), data);
    }

    // 2. 成功但不带数据 (例如只返回一个"删除成功"的提示)
    public static <T> AjaxResult<T> success() {
        return new AjaxResult<>(ErrorEnum.SUCCESS.getCode(), ErrorEnum.SUCCESS.getMessage(), null);
    }

    // 3. 失败并带有自定义错误信息
    public static <T> AjaxResult<T> error(String msg) {
        return new AjaxResult<>(ErrorEnum.SYSTEM_ERROR.getCode(), msg, null);
    }

    // 4. 根据枚举返回错误信息
    public static <T> AjaxResult<T> error(ErrorEnum errorEnum) {
        return new AjaxResult<>(errorEnum.getCode(), errorEnum.getMessage(), null);
    }

    // 5. 根据枚举状态码返回自定义错误信息
    public static <T> AjaxResult<T> error(ErrorEnum errorEnum, String msg) {
        return new AjaxResult<>(errorEnum.getCode(), msg, null);
    }

    // 6. 自定义错误码和错误信息
    public static <T> AjaxResult<T> error(Integer code, String msg) {
        return new AjaxResult<>(code, msg, null);
    }
}
