//package com.asiainfo.aiagent.spliter;
//
//import org.springframework.ai.transformer.splitter.TextSplitter;
//import org.springframework.stereotype.Component;
//
//import java.util.List;
//
//@Component
//public class RecursiveTextSplitter extends TextSplitter {
//
//    @Override
//    protected List<String> splitText(String text) {
//        DocumentSplitter splitter = DocumentSplitters.recursive(800, 100);
//        return splitter.split(new Document(text)).stream().map(TextSegment::text).toList();
//    }
//}
//
