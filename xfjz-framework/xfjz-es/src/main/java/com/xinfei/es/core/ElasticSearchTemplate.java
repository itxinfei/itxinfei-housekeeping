package com.xinfei.es.core;

import com.xinfei.es.core.operations.DocumentOperations;
import com.xinfei.es.core.operations.IndexOperations;

public interface ElasticSearchTemplate {
    DocumentOperations opsForDoc();
    IndexOperations opsForIndex();
}
