package social.socialnetwork.service;

import social.socialnetwork.model.entity.Users;

public interface TokenService {
    String generateJWTToken(Users user, long expirationMinutes);
}
