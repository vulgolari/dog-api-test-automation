package com.dogapi.utils;

public final class ApiConstants {

    private ApiConstants() {}

    public static final String BASE_URL = "https://dog.ceo/api";

    public static final String BREEDS_LIST_ALL       = "/breeds/list/all";
    public static final String BREED_IMAGES          = "/breed/{breed}/images";
    public static final String BREEDS_IMAGE_RANDOM   = "/breeds/image/random";

    public static final String STATUS_SUCCESS = "success";

    public static final String VALID_BREED_LABRADOR  = "labrador";
    public static final String VALID_BREED_HUSKY     = "husky";
    public static final String VALID_BREED_BULLDOG   = "bulldog";

    public static final String INVALID_BREED         = "invalidbreedxyz";

    public static final int CONNECTION_TIMEOUT = 10_000;
    public static final int READ_TIMEOUT       = 15_000;
}
