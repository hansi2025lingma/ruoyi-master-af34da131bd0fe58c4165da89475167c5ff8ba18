package com.ruoyi.web.controller.lingma;

import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import com.ruoyi.common.core.controller.BaseController;

/**
 * 灵码介绍 Controller
 * 
 * @author ruoyi
 */
@Controller
@RequestMapping("/lingma")
public class LingmaController extends BaseController
{
    private String prefix = "lingma";

    /**
     * 灵码介绍页面
     */
    @RequiresPermissions("lingma:intro:view")
    @GetMapping("/intro")
    public String intro(ModelMap mmap)
    {
        return prefix + "/intro";
    }
}
