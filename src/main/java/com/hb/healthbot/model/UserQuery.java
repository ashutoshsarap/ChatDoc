package com.hb.healthbot.model;

import lombok.Data;

@Data
public class UserQuery {

    private String query;

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query;
    }
}
