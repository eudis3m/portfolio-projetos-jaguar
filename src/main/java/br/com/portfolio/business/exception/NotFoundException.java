package br.com.portfolio.business.exception;

public class NotFoundException extends BusinessException {
    private static final long serialVersionUID = 1L;

    public NotFoundException(String code, String message) {
        super(404, code, message);
    }
}

