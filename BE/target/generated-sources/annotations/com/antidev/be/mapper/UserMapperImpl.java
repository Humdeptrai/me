package com.antidev.be.mapper;

import com.antidev.be.dto.response.UserResponse;
import com.antidev.be.entity.User;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-06-10T16:07:39+0700",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 17.0.11 (Oracle Corporation)"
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
        userResponse.userName( user.getUserName() );
        userResponse.email( user.getEmail() );
        userResponse.gender( user.getGender() );
        userResponse.phone( user.getPhone() );
        userResponse.dateOfBirth( user.getDateOfBirth() );
        userResponse.createdAt( user.getCreatedAt() );
        userResponse.updatedAt( user.getUpdatedAt() );
        userResponse.active( user.isActive() );
        userResponse.emailVerified( user.getEmailVerified() );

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
