package com.xor.holdall.data.service.media;

import com.xor.groundwork.springboot.data.service.AbstractEntityFilterableCrudService;
import com.xor.holdall.data.model.media.AppMedia;
import com.xor.holdall.data.repository.media.AppMediaRepository;
import org.springframework.stereotype.Service;

@Service
public class AppMediaService extends AbstractEntityFilterableCrudService<AppMedia, String> {

    protected AppMediaService(AppMediaRepository repo) {
        super(repo);
    }

}
