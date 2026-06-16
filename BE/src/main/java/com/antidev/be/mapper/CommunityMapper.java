package com.antidev.be.mapper;

import com.antidev.be.dto.response.community.*;
import com.antidev.be.entity.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CommunityMapper {

    @Mapping(target = "url", source = "fileUrl")
    @Mapping(target = "uploader", source = "uploader")
    PostAttachmentResponse toPostAttachmentResponse(PostAttachment attachment);

    UserSummaryResponse toUserSummaryResponse(User user);

    CategoryResponse toCategoryResponse(Category category);

    @Mapping(target = "author", source = "author")
    @Mapping(target = "category", source = "category")
    @Mapping(target = "emoteSummary", ignore = true)
    @Mapping(target = "commentCount", ignore = true)
    @Mapping(target = "saveCount", ignore = true)
    @Mapping(target = "savedByCurrentUser", ignore = true)
    @Mapping(target = "attachments", ignore = true)
    PostResponse toPostResponse(Post post);

    @Mapping(target = "postId", source = "post.postId")
    @Mapping(target = "user", source = "user")
    @Mapping(target = "parentCommentId", source = "parentComment.commentId")
    @Mapping(target = "replies", ignore = true)
    @Mapping(target = "attachments", ignore = true)
    @Mapping(target = "replyCount", ignore = true)
    @Mapping(target = "emoteSummary", ignore = true)
    CommentResponse toCommentResponse(Comment comment);

    @Mapping(target = "postCount", ignore = true)
    SavedPostFolderResponse toSavedPostFolderResponse(SavedPostFolder folder);

    @Mapping(target = "post", source = "post")
    @Mapping(target = "folder", source = "folder")
    SavedPostResponse toSavedPostResponse(SavedPost savedPost);

    List<PostResponse> toPostResponseList(List<Post> posts);

    List<CommentResponse> toCommentResponseList(List<Comment> comments);

    List<SavedPostFolderResponse> toSavedPostFolderResponseList(List<SavedPostFolder> folders);

    List<SavedPostResponse> toSavedPostResponseList(List<SavedPost> savedPosts);
}
