package com.asiainfo.aiagent.knowledge;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import com.asiainfo.aiagent.knowledge.utils.AsposeUtil;
import com.asiainfo.aiagent.knowledge.utils.TextParser;
import com.aspose.words.Document;
import com.aspose.words.DocumentBuilder;
import com.aspose.words.SaveOutputParameters;
import com.aspose.words.Section;
import lombok.SneakyThrows;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.InputStreamResource;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.OutputStream;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

public class Test {

     static List<String> defaultPatternList = Arrays.asList(
            "(?<=^)# .*|(?<=\\n)# .*",
            "(?<=\\n)(?<!#)## (?!#).*|(?<=^)(?<!#)## (?!#).*",
            "(?<=\\n)(?<!#)### (?!#).*|(?<=^)(?<!#)### (?!#).*",
            "(?<=\\n)(?<!#)#### (?!#).*|(?<=^)(?<!#)#### (?!#).*",
            "(?<=\\n)(?<!#)##### (?!#).*|(?<=^)(?<!#)##### (?!#).*",
            "(?<=\\n)(?<!#)###### (?!#).*|(?<=^)(?<!#)###### (?!#).*"
    );


    @SneakyThrows
    public static void main(String[] args) {

    }
}
