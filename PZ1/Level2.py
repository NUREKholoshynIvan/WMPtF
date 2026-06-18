def reverse_string(s):
    reversed = ""
    for char in s:
        reversed = char + reversed
    return reversed


text = input("Введіть рядок: ")
result = reverse_string(text)
print(f"Обернений рядок: {result}")
