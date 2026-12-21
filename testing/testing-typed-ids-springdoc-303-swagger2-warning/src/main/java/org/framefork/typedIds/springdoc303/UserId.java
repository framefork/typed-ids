package org.framefork.typedIds.springdoc303;

import org.framefork.typedIds.uuid.ObjectUuid;

import java.util.UUID;

public final class UserId extends ObjectUuid<UserId>
{

    private UserId(final UUID inner)
    {
        super(inner);
    }

    public static UserId random()
    {
        return ObjectUuid.randomUUID(UserId::new);
    }

}
