const fs = require('fs');


function abs(n) {
    return n < 0n ? -n : n;
}

function gcd(a, b) {
    return b === 0n ? a : gcd(b, abs(a % b));
}

class Fraction {
    constructor(numerator, denominator = 1n) {
        if (denominator === 0n) {
            throw new Error("Denominator cannot be zero.");
        }
        // FIX: Use absolute values for a robust GCD calculation.
        const common = gcd(abs(numerator), abs(denominator));
        this.num = numerator / common;
        this.den = denominator / common;

        if (this.den < 0n) {
            this.num = -this.num;
            this.den = -this.den;
        }
    }

    add(other) {
        const newNum = this.num * other.den + other.num * this.den;
        const newDen = this.den * other.den;
        return new Fraction(newNum, newDen);
    }

    multiply(other) {
        return new Fraction(this.num * other.num, this.den * other.den);
    }
}

function parseBigInt(valueStr, base) {
    const digits = '0123456789abcdefghijklmnopqrstuvwxyz';
    let result = 0n;
    const bigIntBase = BigInt(base);
    for (const char of valueStr) {
        const digitValue = digits.indexOf(char.toLowerCase());
        result = result * bigIntBase + BigInt(digitValue);
    }
    return result;
}


try {
    // Make sure to use the filename for the second, larger test case.
    const fileName = "testcase1.json"; // Or whatever you named it
    const jsonContent = fs.readFileSync(fileName, 'utf-8');
    const rootObject = JSON.parse(jsonContent);

    const k = rootObject.keys.k;
    const x_values = [];
    const y_values = [];

    for (let i = 1; i <= k; i++) {
        const key = String(i);
        const point = rootObject[key];
        x_values.push(BigInt(key));
        y_values.push(parseBigInt(point.value, parseInt(point.base)));
    }

    // FIX: Initialize the array with new, distinct Fraction objects.
    let totalCoeffs = Array.from({ length: k }, () => new Fraction(0n));

    for (let j = 0; j < k; j++) {
        let numeratorCoeffs = [1n];
        for (let i = 0; i < k; i++) {
            if (i === j) continue;
            const newCoeffs = Array(numeratorCoeffs.length + 1).fill(0n);
            for (let d = 0; d < numeratorCoeffs.length; d++) {
                newCoeffs[d + 1] += numeratorCoeffs[d];
                newCoeffs[d] -= x_values[i] * numeratorCoeffs[d];
            }
            numeratorCoeffs = newCoeffs;
        }

        let denominator = 1n;
        for (let i = 0; i < k; i++) {
            if (i === j) continue;
            denominator *= (x_values[j] - x_values[i]);
        }

        const termMultiplier = new Fraction(y_values[j], denominator);

        for (let i = 0; i < numeratorCoeffs.length; i++) {
            const coeffAsFraction = new Fraction(numeratorCoeffs[i]);
            totalCoeffs[i] = totalCoeffs[i].add(coeffAsFraction.multiply(termMultiplier));
        }
    }

    // PRINT ONLY THE CONSTANT TERM (a₀)
    const constantTerm = totalCoeffs[0].num;
    console.log(constantTerm.toString());

} catch (error) {
    console.error('An error occurred:', error.message);
}
