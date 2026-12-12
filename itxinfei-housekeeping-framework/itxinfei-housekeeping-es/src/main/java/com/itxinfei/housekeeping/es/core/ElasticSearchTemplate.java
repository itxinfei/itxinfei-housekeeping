package com.itxinfei.housekeeping.es.core;

import com.itxinfei.housekeeping.es.core.operations.DocumentOperations;
import com.itxinfei.housekeeping.es.core.operations.IndexOperations;

public interface ElasticSearchTemplate {
    DocumentOperations opsForDoc();
    IndexOperations opsForIndex();
}
