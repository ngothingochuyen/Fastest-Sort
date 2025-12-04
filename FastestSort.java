package test3_cse201;

import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveAction;

public class FastestSort {
	public static void fastestSort(double[] a) {
		if (a == null || a.length < 2)
			return;
		ForkJoinPool.commonPool().invoke(new QuickSortTask(a, 0, a.length - 1));
	}

	static final int INSERTION_THRESHOLD = 128;
	static final int PARALLEL_THRESHOLD = 10_000;

	static class QuickSortTask extends RecursiveAction {
		/**
		 * 
		 */
		private static final long serialVersionUID = 1L;
		private final double[] a;
		private final int left, right;

		QuickSortTask(double[] a, int left, int right) {
			this.a = a;
			this.left = left;
			this.right = right;
		}

		@Override
		protected void compute() {
			int len = right - left + 1;
			if (len <= 1)
				return;

			if (len <= INSERTION_THRESHOLD) {
				insertionSort(a, left, right);
				return;
			}

			int pivotIndex = (len > 128) ? medianOfNine(a, left, right)
					: medianOfThree(a, left + (len >>> 1), left, right);
			double pivot = a[pivotIndex];

			int[] mids = partition3(a, left, right, pivot);
			int lt = mids[0];
			int gt = mids[1];

			int leftLen = lt - left;
			int rightLen = right - gt + 1;

			if (leftLen > PARALLEL_THRESHOLD && rightLen > PARALLEL_THRESHOLD) {
				invokeAll(new QuickSortTask(a, left, lt - 1), new QuickSortTask(a, gt, right));

			} else if (leftLen > PARALLEL_THRESHOLD) {
				QuickSortTask leftTask = new QuickSortTask(a, left, lt - 1);
				leftTask.fork();
				new QuickSortTask(a, gt, right).compute();
				leftTask.join();

			} else if (rightLen > PARALLEL_THRESHOLD) {
				QuickSortTask rightTask = new QuickSortTask(a, gt, right);
				rightTask.fork();
				new QuickSortTask(a, left, lt - 1).compute();
				rightTask.join();

			} else {
				new QuickSortTask(a, left, lt - 1).compute();
				new QuickSortTask(a, gt, right).compute();
			}
		}
	}

	static int medianOfNine(double[] a, int l, int r) {
		int len = r - l;
		if (len < 8) {
			int mid = (l + r) >>> 1;
			return medianOfThree(a, l, mid, r);
		}

		int step = len / 8;
		int[] idx = { l, l + step, l + 2 * step, l + 3 * step, l + 4 * step, l + 5 * step, l + 6 * step, l + 7 * step,
				r };
		for (int i = 1; i < idx.length; i++) {
			int key = idx[i];
			int j = i - 1;
			while (j >= 0 && a[idx[j]] > a[key]) {
				idx[j + 1] = idx[j];
				j--;
			}
			idx[j + 1] = key;
		}
		return idx[4];
	}

	static int[] partition3(double[] a, int l, int r, double pivot) {
		int i = l, lt = l, gt = r;
		while (i <= gt) {
			if (a[i] < pivot) {
				swap(a, i++, lt++);
			} else if (a[i] > pivot) {
				swap(a, i, gt--);
			} else {
				i++;
			}
		}
		return new int[] { lt, gt + 1 };
	}

	static int medianOfThree(double[] a, int i, int j, int k) {
		if (a[i] < a[j]) {
			if (a[j] < a[k])
				return j;
			else if (a[i] < a[k])
				return k;
			else
				return i;
		} else {
			if (a[i] < a[k])
				return i;
			else if (a[j] < a[k])
				return k;
			else
				return j;
		}
	}

	static void insertionSort(double[] a, int l, int r) {
		for (int i = l + 1; i <= r; i++) {
			double key = a[i];
			int j = i - 1;
			while (j >= l && a[j] > key) {
				a[j + 1] = a[j];
				j--;
			}
			a[j + 1] = key;
		}
	}

	static void swap(double[] a, int i, int j) {
		double t = a[i];
		a[i] = a[j];
		a[j] = t;
	}

}