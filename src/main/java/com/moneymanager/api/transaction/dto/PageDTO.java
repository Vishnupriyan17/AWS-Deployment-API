package com.moneymanager.api.transaction.dto;

import java.util.List;

public record PageDTO<T>(List<T> content, long totalElements, int page, int size) {
}
