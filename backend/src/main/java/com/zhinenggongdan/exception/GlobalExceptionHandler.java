package com.zhinenggongdan.exception;

import com.zhinenggongdan.common.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    
    @ExceptionHandler(NoClassDefFoundError.class)
    public Result<?> handleNoClassDefFoundError(NoClassDefFoundError e) {
        log.error("类定义未找到错误: ", e);
        String message;
        if (e.getMessage() != null && e.getMessage().contains("javax/xml/bind")) {
            message = "系统错误：JDK版本不兼容问题。当前JDK版本(" + System.getProperty("java.version") + 
                    ")缺少JAXB模块。已自动升级JWT库版本解决此问题，请重新启动服务。";
        } else {
            message = "系统错误：找不到类 " + e.getMessage() + "。请检查项目依赖是否完整。";
        }
        return Result.error(500, message);
    }
    
    @ExceptionHandler(InternalAuthenticationServiceException.class)
    public Result<?> handleInternalAuthenticationServiceException(InternalAuthenticationServiceException e) {
        log.error("认证服务异常: ", e);
        Throwable cause = e.getCause();
        String message;
        if (cause instanceof NoClassDefFoundError) {
            if (cause.getMessage() != null && cause.getMessage().contains("javax/xml/bind")) {
                message = "登录失败：JDK版本不兼容。当前JDK版本(" + System.getProperty("java.version") + 
                        ")缺少JAXB模块。已升级JWT库，请重启服务后重试。";
            } else {
                message = "系统依赖错误：缺少必要的类库。请联系技术人员检查系统配置。";
            }
        } else if (cause instanceof BadCredentialsException) {
            message = "用户名或密码错误，请检查后重新输入。";
        } else {
            message = "认证服务异常：" + (e.getMessage() != null ? e.getMessage() : "请稍后重试");
        }
        return Result.error(500, message);
    }
    
    @ExceptionHandler(BadCredentialsException.class)
    public Result<?> handleBadCredentialsException(BadCredentialsException e) {
        log.warn("登录失败：用户名或密码错误");
        return Result.error(401, "用户名或密码错误，请检查后重新输入。");
    }
    
    @ExceptionHandler(AccessDeniedException.class)
    public Result<?> handleAccessDeniedException(AccessDeniedException e) {
        log.warn("权限不足：", e);
        return Result.error(403, "抱歉，您没有权限访问此资源。请联系管理员分配相应权限。");
    }
    
    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class})
    public Result<?> handleValidationException(Exception e) {
        log.warn("参数校验失败: ", e);
        String message = "参数校验失败";
        if (e instanceof MethodArgumentNotValidException) {
            MethodArgumentNotValidException ex = (MethodArgumentNotValidException) e;
            if (ex.getBindingResult().getFieldError() != null) {
                message = ex.getBindingResult().getFieldError().getDefaultMessage();
            }
        } else if (e instanceof BindException) {
            BindException ex = (BindException) e;
            if (ex.getFieldError() != null) {
                message = ex.getFieldError().getDefaultMessage();
            }
        }
        return Result.error(400, message);
    }
    
    @ExceptionHandler(Exception.class)
    public Result<?> handleException(Exception e) {
        log.error("系统异常: ", e);
        String message = getFriendlyMessage(e);
        return Result.error(500, message);
    }
    
    @ExceptionHandler(RuntimeException.class)
    public Result<?> handleRuntimeException(RuntimeException e) {
        log.error("运行时异常: ", e);
        String message = getFriendlyMessage(e);
        return Result.error(message);
    }
    
    private String getFriendlyMessage(Exception e) {
        String message = e.getMessage();
        if (message == null || message.isEmpty()) {
            message = e.getClass().getSimpleName();
        }
        
        if (message.contains("NoClassDefFoundError") || message.contains("javax/xml/bind")) {
            return "系统依赖错误：缺少必要的Java模块。当前JDK版本(" + System.getProperty("java.version") + 
                    ")不包含JAXB模块。已升级JWT库版本，请重启服务。";
        }
        
        if (message.contains("BadCredentials") || message.contains("密码") || message.contains("用户名")) {
            return "用户名或密码错误，请检查后重新输入。";
        }
        
        if (message.contains("AccessDenied") || message.contains("没有权限") || message.contains("权限不足")) {
            return "抱歉，您没有权限执行此操作。请联系管理员。";
        }
        
        if (message.contains("Token") || message.contains("token") || message.contains("JWT") || message.contains("登录状态")) {
            return "登录状态异常，请重新登录。";
        }
        
        if (message.contains("SQLException") || message.contains("数据库") || message.contains("MySQL") || message.contains("连接")) {
            return "数据库连接失败，请检查数据库服务是否正常运行。";
        }
        
        if (message.contains("Connection") || message.contains("连接超时") || message.contains("网络")) {
            return "网络连接失败，请检查网络连接。";
        }
        
        if (message.contains("Timeout") || message.contains("超时")) {
            return "请求超时，请稍后重试。";
        }
        
        if (message.contains("NullPointerException")) {
            return "系统内部错误：空指针异常。请联系技术人员排查。";
        }
        
        return "系统异常：" + message;
    }
}
