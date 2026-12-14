package com.creditscore.datacollection.mapper;

import com.creditscore.common.exception.ExternalApiIntegrationException;
import com.fasterxml.jackson.databind.JsonNode;

/** Shared, validating field readers. Paths use dots for nesting, e.g. "income.monthly". */
abstract class BaseMapper implements ExternalDataMapper {

    protected double number(JsonNode root, String path) {
        JsonNode node = root.at("/" + path.replace('.', '/'));
        if (node.isMissingNode() || !node.isNumber()) {
            throw new ExternalApiIntegrationException(source() + ": missing or non-numeric field '" + path + "'");
        }
        if (node.asDouble() < 0) {
            throw new ExternalApiIntegrationException(source() + ": field '" + path + "' must not be negative");
        }
        return node.asDouble();
    }

    protected int whole(JsonNode root, String path) {
        return (int) Math.round(number(root, path));
    }
}
