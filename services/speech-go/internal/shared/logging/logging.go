// Package logging contains the mandatory Memento Med diagnostic identity for the speech service.
//
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
package logging

// Header is the project-required prefix for every application-owned speech service log entry.
const Header = "【mingmingzeng@zengxiangruiit@gmail.com】"

// Event prefixes a structured clinical speech event name with the mandatory project log header.
func Event(name string) string {
	return Header + " " + name
}
