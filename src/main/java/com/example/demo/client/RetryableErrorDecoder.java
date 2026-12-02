package com.example.demo.client;

import feign.Response;
import feign.RetryableException;
import feign.codec.ErrorDecoder;

public class RetryableErrorDecoder implements ErrorDecoder {

    private final ErrorDecoder defaultDecoder = new ErrorDecoder.Default();

    @Override
    public Exception decode(String methodKey, Response response) {
        Exception exception = defaultDecoder.decode(methodKey, response);
        if (exception instanceof RetryableException) {
            return exception;
        }
        int status = response.status();
        if (status == 500 || status == 503) {
            return new RetryableException(status, exception.getMessage(),
                    response.request().httpMethod(), exception, (Long) null, response.request());
        }
        return exception;
    }
}
