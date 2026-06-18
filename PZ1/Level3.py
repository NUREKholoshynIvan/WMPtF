def is_palindrome(word):
    reversed = ""
    for char in word:
        reversed = char + reversed
    return word == reversed


word = input("Введіть слово: ")

if is_palindrome(word):
    print(f'"{word}" — це паліндром!')
else:
    print(f'"{word}" — не є паліндромом.')
