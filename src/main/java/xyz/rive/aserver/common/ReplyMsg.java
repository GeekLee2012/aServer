package xyz.rive.aserver.common;

import java.util.List;

public class ReplyMsg<T> {
    private int code;
    private String msg;
    private T data;

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public static <T> ReplyMsg<T> okMsg(T data) {
        ReplyMsg<T> okMsg = new ReplyMsg<>();
        okMsg.setCode(200);
        okMsg.setMsg("成功");
        okMsg.setData(data);
        return okMsg;
    }
}
