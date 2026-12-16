package com.cotizarte.backend.application.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

/**
 * Página serializable de forma estable: content, number, size, totalElements, totalPages, first, last.
 * La numeración de páginas comienza en cero.
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CotizArtePageResponse<T> {

    private List<T> content;
    private int number;
    private int size;
    private long totalElements;
    private int totalPages;
    private boolean first;
    private boolean last;

    public static <S, T> CotizArtePageResponse<T> from(Page<S> page, Function<S, T> mapper) {
        return CotizArtePageResponse.<T>builder()
                .content(page.getContent().stream().map(mapper).toList())
                .number(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .build();
    }
}
