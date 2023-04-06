package com.xor.holdall.config;

import com.vaadin.flow.router.*;
import com.xor.vaadinstarter.config.security.annotations.PublicView;
import com.xor.vaadinstarter.utils.StarterConstants;

import javax.servlet.http.HttpServletResponse;

@PageTitle(StarterConstants.TITLE_NOT_FOUND)
@PublicView
public class Custom404Page extends RouteNotFoundError {

    @Override
    public int setErrorParameter(BeforeEnterEvent event, ErrorParameter<NotFoundException> parameter) {
        getElement().executeJs("window.location = '/'");
        return HttpServletResponse.SC_TEMPORARY_REDIRECT;
    }

}