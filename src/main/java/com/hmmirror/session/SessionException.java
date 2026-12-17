// HMMirror macOS edition by Bewilds/伴野人. Modified from taxiao213/hnscrcpy v1.0.3.
package com.hmmirror.session;

/**
 * 会话层异常。message 面向用户，cause 保留原始堆栈。
 *
 * @Author: taxiao
 * WeChat：他晓
 * CSDN:http://blog.csdn.net/yin13753884368/article
 * Github:https://github.com/taxiao213
 */

public class SessionException extends RuntimeException {

    public SessionException(String message) {
        super(message);
    }

    public SessionException(String message, Throwable cause) {
        super(message, cause);
    }
}
