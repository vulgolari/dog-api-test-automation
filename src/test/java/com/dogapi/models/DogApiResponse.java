package com.dogapi.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;
import java.util.Map;

public class DogApiResponse {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class BreedsListResponse {
        public Map<String, List<String>> message;
        public String status;

        public boolean hasBreed(String breed) {
            return message != null && message.containsKey(breed);
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ImagesResponse {
        public Object message;
        public String status;
        public String code;
    }
}
