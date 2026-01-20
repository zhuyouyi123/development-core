package com.dev.mqtt.client.starter.properties;

import lombok.Getter;
import lombok.Setter;

/**
 * Emqx Broker
 *
 */
@Getter
@Setter
public class EmqxBroker {

    /**
     * host
     */
    private String host = "192.168.10.15";
    /**
     * port
     */
    private int port = 48082;
    /**
     * 用户名
     */
    private String username = "OpenServer";
    /**
     * 密码
     */
    private String password = "OpenServerEmqX2021";

    /**
     * host
     */
    // private String host = "192.168.2.70";
    /**
     * port
     */
    // private int port = 1883;
    /**
     * 用户名
     */
    // private String username = "admin";
    /**
     * 密码
     */
    // private String password = "emqx@1234567";
    /**
     * 连接超时，单位秒
     */
    private int connectTimeout = 5;
    /**
     * 保持存活时间，单位秒
     */
    private int keepAlive = 10;
    /**
     * 如果 CONNECT 报文中的 Clean Start 为 1，客户端和服务端必须丢弃任何已存在的会话，并开始一个新的会话。
     * 如果 CONNECT 报文中的 Clean Start 为 0，并且存在一个关联此客户端标识符的会话，服务端必须基于此会话的状态恢复与客户端的通信。如果不存在任何关联此客户端标识符的会话，服务端必须创建一个新的会话。
     */
    private boolean cleanStart = true;
    /**
     * Session Expiry Interval 以秒为单位，如果 Session Expiry Interval 设置为 0 或者未指定，会话将在网络连接关闭时结束。
     * 如果 Session Expiry Interval 为 0xFFFFFFFF ，则会话永不过期。
     * 如果网络连接关闭时（DISCONNECT 报文中的 Session Expiry Interval 可以覆盖 CONNECT 报文中的设置） Session Expiry Interval 大于0，则客户端与服务端必须存储会话状态 。
     */
    private long sessionExpiryInterval = 0L;
}
