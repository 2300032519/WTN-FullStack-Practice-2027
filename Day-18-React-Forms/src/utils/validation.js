export const DEPARTMENTS = ['CSE', 'ECE', 'IT', 'MECH', 'CIVIL']
export const GENDERS = ['Male', 'Female', 'Other']

// Roll number rule: 2 digits (admission year), 2-3 capital letters (branch), 3 digits. Example: 23CS001
// (An assumption for this exercise: change the pattern here to match your college's real format.)
const ROLL_NUMBER_PATTERN = /^\d{2}[A-Z]{2,3}\d{3}$/
const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/
const NAME_PATTERN = /^[A-Za-z .]+$/

// One validation function used by BOTH forms. It returns an object such as { email: 'message' };
// an empty object means the data is valid.
export function validateStudent(values) {
  const errors = {}

  const name = (values.studentName ?? '').trim()
  if (!name) {
    errors.studentName = 'Student name is required'
  } else if (name.length < 3) {
    errors.studentName = 'Name must have at least 3 characters'
  } else if (!NAME_PATTERN.test(name)) {
    errors.studentName = 'Name can contain only letters, spaces and dots'
  }

  const roll = (values.rollNumber ?? '').trim()
  if (!roll) {
    errors.rollNumber = 'Roll number is required'
  } else if (!ROLL_NUMBER_PATTERN.test(roll)) {
    errors.rollNumber = 'Roll number must look like 23CS001 (2 digits, 2-3 capital letters, 3 digits)'
  }

  const email = (values.email ?? '').trim()
  if (!email) {
    errors.email = 'Email is required'
  } else if (!EMAIL_PATTERN.test(email)) {
    errors.email = 'Enter a valid email address, for example name@example.com'
  }

  if (!values.department) {
    errors.department = 'Please select a department'
  }

  if (!values.gender) {
    errors.gender = 'Please select a gender'
  }

  return errors
}
