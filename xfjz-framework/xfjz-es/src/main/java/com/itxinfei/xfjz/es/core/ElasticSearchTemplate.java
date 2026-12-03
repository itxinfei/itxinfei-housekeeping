package com.itxinfei.xfjz.es.core;

import com.itxinfei.xfjz.es.core.operations.DocumentOperations;
import com.itxinfei.xfjz.es.core.operations.IndexOperations;

public interface ElasticSearchTemplate {
    DocumentOperations opsForDoc();
    IndexOperations opsForIndex();
}
