package com.asiainfo.aiagent.knowledge.utils;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.UUID;
import com.aspose.words.Document;
import lombok.SneakyThrows;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.InputStream;

public class AsposeUtil {

    private static final String DEFAULT_FILE_DIR = "tmpDocFile/";

    @SneakyThrows
    public static File docx2Md(InputStream docxFile) {
        getLicense();
        String tmpFileName = DEFAULT_FILE_DIR+System.currentTimeMillis() +"/"+ UUID.fastUUID() +".md";
        Document document = new Document(docxFile);
        document.save(tmpFileName);
        docxFile.close();
       return  new File(tmpFileName);
    }

    @SneakyThrows
    public static File pdf2Md(InputStream docFile) {
        getLicense();

        docFile.close();

        return null;
    }

    @SneakyThrows
    private static void getLicense() {
//        try (InputStream is = AsposeUtil.class.getClassLoader().getResourceAsStream("License.xml")) {
//            License license = new License();
//            license.setLicense(is);
//        }
    }



}
