package com.family.ordering.service;

import com.family.ordering.dto.response.ImageResourceResponse;
import java.util.List;

public interface ResourceService {

    List<ImageResourceResponse> listImages(String keyword);
}
