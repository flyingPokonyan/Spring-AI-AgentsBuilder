package com.asiainfo.aiagent.main.common;

import java.io.Serializable;


/**
 * 统一响应格式
 *
 * @author Angus
 * @date
 */
public class R<T> implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** 成功 */
    public static final int SUCCESS = 200;

    /** 失败 */
    public static final int FAIL = 500;

    private int code;

    private String msg;

    private T data;

    public static <T> R<T> ok()
    {
        return restR(null, SUCCESS, null);
    }

    public static <T> R<T> ok(T data)
    {
        return restR(data, SUCCESS, "操作成功");
    }

    public static <T> R<T> ok(T data, String msg)
    {
        return restR(data, SUCCESS, msg);
    }

    public static <T> R<T> fail()
    {
        return restR(null, FAIL, null);
    }

    public static <T> R<T> fail(String msg)
    {
        return restR(null, FAIL, msg);
    }

    public static <T> R<T> fail(T data)
    {
        return restR(data, FAIL, null);
    }

    public static <T> R<T> fail(T data, String msg)
    {
        return restR(data, FAIL, msg);
    }

    public static <T> R<T> fail(int code, String msg)
    {
        return restR(null, code, msg);
    }

    private static <T> R<T> restR(T data, int code, String msg)
    {
        R<T> apiR = new R<>();
        apiR.setCode(code);
        apiR.setData(data);
        apiR.setMsg(msg);
        return apiR;
    }

    public int getCode()
    {
        return code;
    }

    public void setCode(int code)
    {
        this.code = code;
    }

    public String getMsg()
    {
        return msg;
    }

    public void setMsg(String msg)
    {
        this.msg = msg;
    }

    public T getData()
    {
        return data;
    }

    public void setData(T data)
    {
        this.data = data;
    }

    public static <T> Boolean isError(R<T> ret)
    {
        return !isSuccess(ret);
    }

    public static <T> Boolean isSuccess(R<T> ret)
    {
        return R.SUCCESS == ret.getCode();
    }
}
