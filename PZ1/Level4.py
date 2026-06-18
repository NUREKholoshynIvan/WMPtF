def quicksort(arr):
    if len(arr) <= 1:
        return arr

    pivot = arr[len(arr) // 2]
    left = []
    middle = []
    right = []

    for x in arr:
        if x < pivot:
            left.append(x)
        elif x == pivot:
            middle.append(x)
        else:
            right.append(x)

    return quicksort(left) + middle + quicksort(right)


n = int(input("Введіть кількість елементів: "))
arr = []
for i in range(n):
    num = float(input(f"Елемент {i + 1}: "))
    arr.append(num)

sorted_arr = quicksort(arr)
print(f"Відсортований масив: {sorted_arr}")
