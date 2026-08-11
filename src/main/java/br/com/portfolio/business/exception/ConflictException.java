package br.com.portfolio.business.exception;

public class ConflictException extends BusinessException {
    private static final long serialVersionUID = 1L;

    public ConflictException(String code, String message) {
        super(409, code, message);
    }
}

