package com.idle.item.controller;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.idle.common.domain.R;
import com.idle.common.exception.BadRequestException;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;

@Api(tags = "文件上传接口")
@RestController
@RequestMapping("/upload")
public class UploadController {

    // Docker 容器内的路径，需要挂载到宿主机
    private static final String UPLOAD_DIR = "/data/images";

    // Nginx 的访问地址 (前端访问图片的基地址)
    private static final String IMAGE_DOMAIN = "http://192.168.159.101/images/";

    @ApiOperation("图片上传接口")
    @PostMapping("/image")
    public R<String> uploadImage(@RequestParam("file") MultipartFile file){
        if (file.isEmpty()){
            throw new BadRequestException("文件上传不能为空");
        }

        // 获取原始文件名
        String originalFilename = file.getOriginalFilename();
        // 获取文件后缀
        String suffix = StrUtil.subAfter(originalFilename, ".", true);
        // 生成新文件名，UUID
        String fileName = IdUtil.simpleUUID() + "." + suffix;

        File dest = new File(UPLOAD_DIR, fileName);
        if (!dest.getParentFile().exists()){
            dest.getParentFile().mkdirs();
        }

        try{
            // 保存文件
            file.transferTo(dest);
            // 返回可访问的 URL
            return R.ok(IMAGE_DOMAIN + fileName);
        }catch (Exception e ){
            e.printStackTrace();
            throw new BadRequestException("文件上传失败");
        }
    }
}
