package org.framefork.typedIds.springdoc303;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DummyController
{

    @GetMapping("/api/user")
    public UserResponse user()
    {
        return new UserResponse(UserId.random(), "one");
    }

    public record UserResponse(UserId id, String title)
    {

    }

}
