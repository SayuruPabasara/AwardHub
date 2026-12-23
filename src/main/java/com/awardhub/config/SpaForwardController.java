package com.awardhub.config;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Forwards client-side React Router paths (e.g. /admin/dashboard, /organizer/categories)
 * to /index.html when the built Vite SPA is bundled inside Spring Boot's static resources.
 *
 * Paths starting with /api or containing a file extension (e.g. .js, .css, .svg, .png)
 * are excluded so REST endpoints and static assets continue to resolve normally.
 */
@Controller
public class SpaForwardController {

    @GetMapping(value = {
            "/{path:^(?!api$)[^\\.]*}",
            "/{path:^(?!api$)[^\\.]*}/{subpath:[^\\.]*}",
            "/{path:^(?!api$)[^\\.]*}/{subpath:[^\\.]*}/{tail:[^\\.]*}"
    })
    public String forward() {
        return "forward:/index.html";
    }
}
