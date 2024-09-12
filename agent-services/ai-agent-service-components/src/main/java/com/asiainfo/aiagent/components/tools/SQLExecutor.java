package com.asiainfo.aiagent.components.tools;

import com.baomidou.mybatisplus.extension.toolkit.SqlRunner;

import java.util.List;
import java.util.Map;

public class SQLExecutor {


    public static List<Map<String, Object>> execute(String sql){

        return SqlRunner.db().selectList(sql);
    }
}
