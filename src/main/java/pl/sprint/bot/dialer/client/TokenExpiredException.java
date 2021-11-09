/*
 * Copyright © 2021 Sprint S.A.
 * Contact: slawomir.kostrzewa@sprint.pl

 */
package pl.sprint.bot.dialer.client;

/**
 *
 * @author Sławomir Kostrzewa
 */
public class TokenExpiredException extends Exception
{
    public TokenExpiredException(String errorMessage)
    {
        super(errorMessage);
    }
}
