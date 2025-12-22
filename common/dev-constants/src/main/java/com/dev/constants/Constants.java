package com.dev.constants;

/**
 * 常量
 *
 */
public class Constants {

    /*========== 常见符号 Begin ==========*/

    /**
     * 英文逗号
     */
    public static final String ENG_COMMA = ",";

    /**
     * 中文逗号
     */
    public static final String CN_COMMA = "，";


    /**
     * 英文斜杆
     */
    public static final String ENG_DIAGONAL = "/";

    /**
     * 中文顿号
     */
    public static final String CN_DUN_HAO = "、";


    /**
     * 英文分号
     */
    public static final String ENG_SEMICOLON = ";";

    /**
     * 英文冒号
     */
    public static final String ENG_COLON = ":";

    /**
     * 百分号冒号
     */
    public static final String ENG_PERCENT = "%";

    /**
     * 英文句号
     */
    public static final String ENG_PERIOD = ".";

    /*========== 常见符号 End ==========*/

    /*========== 自定义请求头 Begin ==========*/

    /**
     * http 请求头 X-BuildId
     */
    public static final String HEADER_X_BUILD_ID = "X-BuildId";
    /**
     * http 请求头 X-Token
     */
    public static final String HEADER_X_TOKEN = "X-Token";
    /**
     * http 请求头 X-Timestamp
     */
    public static final String HEADER_X_TIMESTAMP = "X-Timestamp";
    /**
     * http 请求头 X-SignId
     */
    public static final String HEADER_X_SIGN_ID = "X-SignId";
    /**
     * http 返回头 X-RequestId
     */
    public static final String HEADER_X_REQUEST_ID = "X-RequestId";
    /**
     * http 返回头 X-OperationMode
     */
    public static final String HEADER_X_OPERATION_MODE = "X-OperationMode";

    /*========== 自定义请求头 End ==========*/

    /*========== 请求返回值 Begin ==========*/

    /**
     * 默认请求成功code
     */
    public static final int DEFAULT_REQUEST_SUCCESS_CODE = 0;
    public static final int DEFAULT_REQUEST_FAIL_CODE = -90;

    /*========== 请求返回值 End ==========*/

    /*========== bean名称 Begin ==========*/

    /**
     * mysql 事务管理器 bean名称
     */
    public static final String BEAN_NAME_MYSQL_TRANSACTION_MANAGER = "mysqlTransactionManager";
    /**
     * mongo 事务管理器 bean名称
     */
    public static final String BEAN_NAME_MONGO_TRANSACTION_MANAGER = "mongoTransactionManager";
    /*========== bean名称 End ==========*/
}
