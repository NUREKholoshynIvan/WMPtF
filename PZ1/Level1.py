def find_min(a, b, c):
    min = a
    if b < min:
        min = b
    if c < min:
        min = c
    print(f"Найменше число: {min}")

a = float(input("Введіть перше число: "))
b = float(input("Введіть друге число: "))
c = float(input("Введіть третє число: "))

find_minimum(a, b, c)
