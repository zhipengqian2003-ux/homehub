package com.qianzhipeng.video.mapper;

import com.qianzhipeng.video.dto.VideoProfile;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface VideoProfileMapper {
    @Insert("INSERT IGNORE INTO video_profiles (user_id, nickname, room_id) " +
            "SELECT id, username, #{roomId} FROM video_users WHERE id = #{userId}")
    int createDefaultIfMissing(@Param("userId") Integer userId, @Param("roomId") String roomId);

    @Select("SELECT nickname, room_id AS roomId FROM video_profiles WHERE user_id = #{userId}")
    VideoProfile findByUserId(@Param("userId") Integer userId);

    @Update("UPDATE video_profiles SET nickname = #{nickname}, room_id = #{roomId} WHERE user_id = #{userId}")
    int update(@Param("userId") Integer userId, @Param("nickname") String nickname,
               @Param("roomId") String roomId);
}
