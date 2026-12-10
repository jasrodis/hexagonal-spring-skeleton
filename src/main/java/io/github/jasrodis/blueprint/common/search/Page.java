package io.github.jasrodis.blueprint.common.search;

import lombok.NonNull;
import lombok.Value;
import lombok.experimental.Accessors;

import java.util.List;

/** One page of a query result. Pages are numbered from 0. */
@Value
@Accessors(fluent = true)
public class Page<T> {

    @NonNull
    List<T> items;
    int page;
    int size;
    long total;

    public int totalPages() {
        return size == 0 ? 0 : (int) ((total + size - 1) / size);
    }
}
