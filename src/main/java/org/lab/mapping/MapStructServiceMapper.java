package org.lab.mapping;

public interface MapStructServiceMapper<E, RDTO> {
    RDTO map(E source);
}
