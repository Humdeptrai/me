package com.antidev.be.mapper;

import com.antidev.be.dto.response.UserResponse;
import com.antidev.be.entity.User;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-06-03T22:05:06+0700",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.46.0.v20260407-0427, environment: Java 21.0.10 (Eclipse Adoptium)"
)
@Component
public class UserMapperImpl implements UserMapper {

    @Override
    public UserResponse toUserResponse(User user) {
        if ( user == null ) {
            return null;
        }

        UserResponse.UserResponseBuilder userResponse = UserResponse.builder();

        userResponse.userId( user.getUserId() );
        userResponse.role( mapRoleName( user.getRole() ) );
        userResponse.age( calculateAge( user.getDateOfBirth() ) );
        userResponse.active( user.isActive() );
        userResponse.createdAt( user.getCreatedAt() );
        userResponse.dateOfBirth( user.getDateOfBirth() );
        userResponse.email( user.getEmail() );
        userResponse.emailVerified( user.getEmailVerified() );
        userResponse.gender( user.getGender() );
        userResponse.phone( user.getPhone() );
        userResponse.updatedAt( user.getUpdatedAt() );
        userResponse.userName( user.getUserName() );

        return userResponse.build();
    }

    @Override
    public List<UserResponse> toUserResponseList(List<User> users) {
        if ( users == null ) {
            return null;
        }

        List<UserResponse> list = new ArrayList<UserResponse>( users.size() );
        for ( User user : users ) {
            list.add( toUserResponse( user ) );
        }

        return list;
    }
}
