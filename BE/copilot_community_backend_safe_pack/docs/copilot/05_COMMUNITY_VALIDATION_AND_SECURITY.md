# 05 — Community Validation and Security

## Auth rule

Write actions require authenticated user.

Read actions may be public only if existing security config allows. Otherwise keep them authenticated based on current project behavior.

## Active user rule

If existing `User.active` exists, write actions require `active == true`.

Blocked inactive users cannot:

- create post
- update post
- delete post
- comment
- emote
- save post
- create folder

## Ownership rules

| Action | Required owner/admin rule |
|---|---|
| Update post | post.author == currentUser |
| Delete post | post.author == currentUser |
| Update comment | comment.user == currentUser |
| Delete comment | comment.user == currentUser |
| Update folder | folder.user == currentUser |
| Delete folder | folder.user == currentUser |
| Hide post | admin only |
| Hide comment | admin only |
| Delete post by admin | admin only |
| Delete comment by admin | admin only |

## Post validation

- Content required.
- Content max length from config or default `5000`.
- Title optional.
- Title max length from config or default `255`.
- Category can be nullable if the spec allows.
- Cannot update/delete hidden/deleted post unless admin.

## Comment validation

- Content required.
- Content max length from config or default `2000`.
- Parent comment must belong to the same post.
- Parent comment cannot be hidden/deleted.
- Depth cannot exceed config `maxDepth`, default `10`.
- Cannot comment on hidden/deleted post.

## Emote validation

- Emote type must be one of:

```text
LIKE, LOVE, HAHA, WOW, SAD, ANGRY
```

- One user has one emote per post.
- Adding emote when already exists should update type, not create duplicate.
- Removing non-existing emote should return suitable error or idempotent success based on existing style. If unclear, ask.

## Saved post validation

- One save per user per post.
- Saving same post twice returns `ALREADY_SAVED`.
- Folder must belong to current user.
- Unsave only current user's save.

## Category validation

- Category name required.
- Category name unique.
- Admin-only create/update/delete if role support exists.
- If admin check convention is unclear, ask before coding admin endpoints.

## Data exposure rule

Do not return sensitive user data in author response.

Allowed author fields:

```text
userId
userName
avatar if exists
```

Do not expose:

```text
passwordHash
googleId
refreshToken
email unless explicitly needed
```
