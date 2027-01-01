package com.itxinfei.housekeeping.es.core.operations;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import lombok.extern.slf4j.Slf4j;

/**
 * @author itxinfei（心飞为你飞）
 */
@Slf4j
public class DefaultIndexOperations implements IndexOperations{
    private final ElasticsearchClient elasticsearchClient;

    public DefaultIndexOperations(ElasticsearchClient elasticsearchClient) {
        this.elasticsearchClient = elasticsearchClient;
    }
}
