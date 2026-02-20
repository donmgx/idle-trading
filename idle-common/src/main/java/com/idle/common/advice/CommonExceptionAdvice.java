package com.idle.common.advice;

import com.idle.common.domain.R;
import com.idle.common.exception.BadRequestException;
import com.idle.common.exception.BizIllegalException;
import com.idle.common.exception.ForbiddenException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j
public class CommonExceptionAdvice {

    // 1. 捕获自定义业务异常 (BizIllegalException)
    // 比如：余额不足、库存不够、密码错误
    @ExceptionHandler(BizIllegalException.class)
    public R<Void> handleBizIllegalException(BizIllegalException e) {
        log.warn("业务异常 -> {}", e.getMessage());
        // 返回 R.error(code, msg)
        return R.error(e.getMessage());
    }

    // 2. 捕获参数校验异常 (@Validated 校验失败)
    // 比如：用户名为空、密码太短
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public R<Void> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        // 取出校验失败的第一条信息
        String msg = e.getBindingResult().getFieldError().getDefaultMessage();
        log.warn("参数校验失败 -> {}", msg);
        return R.error(msg);
    }

    // 3. 捕获 BadRequestException (通常对应 400)
    @ExceptionHandler(BadRequestException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public R<Void> handleBadRequestException(BadRequestException e) {
        log.error("请求参数错误 -> {}", e.getMessage());
        return R.error(e.getMessage());
    }

    // 4. 捕获 ForbiddenException (通常对应 403/401)
    @ExceptionHandler(ForbiddenException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public R<Void> handleForbiddenException(ForbiddenException e) {
        log.warn("权限不足 -> {}", e.getMessage());
        return R.error(403, e.getMessage());
    }

    // 5. 捕获所有未知的 RuntimeException (兜底)
    // 比如：NullPointerException, IndexOutOfBoundsException
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public R<Void> handleException(Exception e) {
        log.error("系统未知异常", e);
        // 不直接把堆栈信息给前端，只给模糊提示，防止泄露
        return R.error("系统繁忙，请稍后再试");
    }
}
