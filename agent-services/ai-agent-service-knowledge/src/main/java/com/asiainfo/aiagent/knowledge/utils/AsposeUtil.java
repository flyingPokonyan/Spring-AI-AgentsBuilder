package com.asiainfo.aiagent.knowledge.utils;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.UUID;

import com.aspose.words.SaveFormat;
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
        com.aspose.words.Document document = new com.aspose.words.Document(docxFile);
        document.save(tmpFileName, SaveFormat.MARKDOWN);
        docxFile.close();
       return  new File(tmpFileName);
    }

    @SneakyThrows
    public static File pdf2Md(InputStream docFile) {
        getLicense();
        String tmpFileName = DEFAULT_FILE_DIR+System.currentTimeMillis() +"/"+ UUID.fastUUID() +".md";

        com.aspose.pdf.Document document = new com.aspose.pdf.Document(docFile);
        document.save(tmpFileName, com.aspose.pdf.SaveFormat.Markdown);
        docFile.close();
        return  new File(tmpFileName);
    }

    @SneakyThrows
    private static void getLicense() {
//        try (InputStream is = AsposeUtil.class.getClassLoader().getResourceAsStream("License.xml")) {
//            License license = new License();
//            license.setLicense(is);
//        }
    }



}
