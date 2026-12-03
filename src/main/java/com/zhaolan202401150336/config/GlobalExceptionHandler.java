package com.zhaolan202401150336.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器：将参数校验与数据库外键约束异常转换为可读 JSON 提示
 *
 * @author 赵岚 (202401150336)
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(IllegalArgumentException.class)
    public ApiResult<Void> handleIllegalArgument(IllegalArgumentException ex) {
        return ApiResult.fail(400, ex.getMessage());
    }

    @ExceptionHandler(DuplicateKeyException.class)
    public ApiResult<Void> handleDuplicateKey(DuplicateKeyException ex) {
        log.warn("唯一键冲突: {}", ex.getMessage());
        return ApiResult.fail(409, "数据已存在，请勿重复添加（例如该宠物已有健康档案）");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ApiResult<Void> handleDataIntegrity(DataIntegrityViolationException ex) {
        log.warn("数据库完整性约束异常: {}", ex.getMessage());
        return ApiResult.fail(409, "存在外键关联数据，无法直接执行该操作，请先清理关联记录");
    }

    @ExceptionHandler(Exception.class)
    public ApiResult<Void> handleException(Exception ex) {
        log.error("系统内部异常", ex);
        return ApiResult.fail(500, "服务器处理失败：" + ex.getMessage());
    }
}
