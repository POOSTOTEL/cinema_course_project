module org.openjfx {
    requires transitive javafx.controls;
    requires transitive javafx.base;
    requires java.net.http;
    requires com.fasterxml.jackson.databind;
    requires com.fasterxml.jackson.datatype.jsr310;
    
    exports org.openjfx;
    exports org.openjfx.controller;
    exports org.openjfx.model;
    exports org.openjfx.screen;
    exports org.openjfx.api;
    exports org.openjfx.api.exception;
    exports org.openjfx.dto;
    exports org.openjfx.dto.request;
    exports org.openjfx.dto.common;
    exports org.openjfx.config;
}
