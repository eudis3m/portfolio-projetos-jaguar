package br.com.portfolio.business.exception;

public class ValidationException extends BusinessException {
    private static final long serialVersionUID = 1L;

    public ValidationException(String code, String message) {
        super(422, code, message);
    }
}

