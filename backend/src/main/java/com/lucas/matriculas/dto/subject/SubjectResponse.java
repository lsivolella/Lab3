package com.lucas.matriculas.dto.subject;

import java.math.BigDecimal;

public record SubjectResponse(String id, String code, String name, int credits, BigDecimal price) {
}
