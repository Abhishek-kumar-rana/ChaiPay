package com.chaipay.dto.response;

import java.util.List;

public record CursorPagedResponse<T>(
        List<T> items,
        PaymentCursor nextCursor,
        boolean hasNext
) {
}
