// HMMirror macOS edition by Bewilds/伴野人. Modified from taxiao213/hnscrcpy v1.0.3.
package com.hmmirror.stream;

/**
 * 编码视频流来源。
 *
 * @Author: taxiao
 * WeChat：他晓
 * CSDN:http://blog.csdn.net/yin13753884368/article
 * Github:https://github.com/taxiao213
 */

public interface StreamProvider {

    /** 启动流；就绪/帧/错误通过 sink 异步回调。 */
    void start(FrameSink sink);

    /** 停止流并释放设备端资源；幂等。 */
    void stop();

    boolean isRunning();
}
