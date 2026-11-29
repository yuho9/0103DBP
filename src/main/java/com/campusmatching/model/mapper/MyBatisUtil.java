
package com.campusmatching.model.mapper;

import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.Configuration;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;

public class MyBatisUtil {

    private static SqlSessionFactory factory;

    private MyBatisUtil() { }

    private static synchronized SqlSessionFactory getFactory() {
        if (factory == null) {
            Environment env = new Environment("campus", new JdbcTransactionFactory(), new ConnectionManagerDataSource());
            Configuration config = new Configuration(env);
            // config.setLogImpl(org.apache.ibatis.logging.stdout.StdOutImpl.class);
            config.addMapper(ProjectMapper.class);
            config.addMapper(MemberMapper.class);
            config.addMapper(HomeRecommendationMapper.class);
            config.addMapper(MyPageCountsMapper.class);
            factory = new SqlSessionFactoryBuilder().build(config);
        }
        return factory;
    }

    public static SqlSession openSession() {
        return getFactory().openSession(true);
    }
}
