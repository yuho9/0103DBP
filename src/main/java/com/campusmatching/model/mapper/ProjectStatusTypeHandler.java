
package com.campusmatching.model.mapper;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;

import com.campusmatching.model.domain.ProjectStatus;

public class ProjectStatusTypeHandler
        extends BaseTypeHandler<ProjectStatus> {

    @Override
    public void setNonNullParameter(
            PreparedStatement ps,
            int i,
            ProjectStatus parameter,
            JdbcType jdbcType
    ) throws SQLException {

        ps.setString(i, parameter.getCode());
    }

    @Override
    public ProjectStatus getNullableResult(
            ResultSet rs,
            String columnName
    ) throws SQLException {

        return ProjectStatus.fromCode(
                rs.getString(columnName)
        );
    }

    @Override
    public ProjectStatus getNullableResult(
            ResultSet rs,
            int columnIndex
    ) throws SQLException {

        return ProjectStatus.fromCode(
                rs.getString(columnIndex)
        );
    }

    @Override
    public ProjectStatus getNullableResult(
            CallableStatement cs,
            int columnIndex
    ) throws SQLException {

        return ProjectStatus.fromCode(
                cs.getString(columnIndex)
        );
    }
}
