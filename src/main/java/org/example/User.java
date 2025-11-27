package org.example;

public class User implements Comparable<User> {

    private final String name;      // Email / username
    private final String password;  // User password

    public User(String name, String password) {
        if (name == null || name.length() > 50)  // check email size
            throw new IllegalArgumentException("Username is too long, try something shorter");
        if (!emailCheck(name)) // email Validation
            throw new IllegalArgumentException("Please enter a valid Email as username");
        if (!passwordCheck(password)) // password Validation
            throw new IllegalArgumentException("Please enter a valid password");

        this.name = name;
        this.password = password;
    }

    // checks if the email looks legal
    private boolean emailCheck(String mail) {
        if (mail == null) return false;

        int aPos = mail.indexOf('@');      // find '@'
        int dotPos = mail.lastIndexOf('.'); // find last dot '.'

        // check if contain '@' and '.' in correct places
        if (aPos <= 0 || dotPos <= aPos + 1 || dotPos >= mail.length() - 1)
            return false;

        // email parts:
        String part1 = mail.substring(0, aPos);       // before '@'
        String part2 = mail.substring(aPos + 1, dotPos); // between '@' and last dot '.'
        String part3 = mail.substring(dotPos + 1);     // after dot '.'

        if (part1.isEmpty() || part2.isEmpty() || part3.isEmpty())   // check if all parts exist and not empty
            return false;

        // first part:
        if (!matchPattern(part1, "._%+-"))
            return false;

        // second part: starts with letter/digit, can contain "dot" and '-'
        if (!Character.isLetterOrDigit(part2.charAt(0)) || !matchPattern(part2, ".-"))
            return false;

        // third part: letters only, at least 2
        if (part3.length() < 2)
            return false;
        for (int i = 0; i < part3.length(); i++) {
            char c = part3.charAt(i);
            if (!Character.isLetter(c))
                return false;
        }

        return true;
    }

    // checks if the password follows the rules
    private boolean passwordCheck(String pwd) {
        if (pwd == null) return false;

        int size = pwd.length();  // password length

        if (size < 8)   // check length limits
            throw new IllegalArgumentException("Your password is too short, add more characters");
        if (size > 12)   // check length limits
            throw new IllegalArgumentException("Your password is too long, try a shorter one");

        // Password conditions:
        boolean letter = false;
        boolean num = false;
        boolean sign = false;
        String symbols = "@!#$%-+^&*()=_";  // allowed symbols

        // go through each character in the password and check it
        for (int i = 0; i < size; i++) {
            char ch = pwd.charAt(i);

            if (Character.isLetter(ch))
                letter = true;

            else if (Character.isDigit(ch))
                num = true;

            else if (symbols.indexOf(ch) >= 0)
                sign = true;

            else
                return false; // it's illegal
        }

        // password should contain letter, number, symbol
        return letter && num && sign;
    }

    // check if every char in text is letter or digit or in allowed
    private boolean matchPattern(String str, String conditions) {
        for (char c : str.toCharArray()) {
            if (!(Character.isLetterOrDigit(c) || conditions.indexOf(c) >= 0))
                return false;
        }
        return true;
    }

    // Needed for comparing Users (used in sorting)
    public int compareTo(User other) {
        return this.name.compareTo(other.name);
    }

    // Lab 3
    public String getName() {
        return name;
    }

    public String getPassword() {
        return password;
    }

    @Override
    public String toString() {
        return name + " " + password;
    }
}
