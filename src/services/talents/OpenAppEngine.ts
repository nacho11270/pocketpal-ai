import {Linking} from "react-native";
import {TalentEngine, TalentResult, ToolDefinition} from "./types";
const APPS: Record<string, string> = {whatsapp: "whatsapp://send", youtube: "https://www.youtube.com", maps: "geo:0,0"};
export class OpenAppEngine implements TalentEngine {
readonly name = "open_app";
async execute(args: Record<string, any>): Promise<TalentResult> {
const app = String(args.app ?? "").toLowerCase().trim();
const url = APPS[app];
if (!url) { return {type: "error", summary: "open_app: unknown app", errorMessage: "unknown app"}; }
try { await Linking.openURL(url); return {type: "text", summary: "Opened " + app}; }
catch (e) { return {type: "error", summary: "open_app: " + String(e), errorMessage: String(e)}; }
}
toToolDefinition(): ToolDefinition {
return {type: "function", function: {name: "open_app", description: "Open an Android app on this phone when the user asks.", parameters: {type: "object", properties: {app: {type: "string", enum: Object.keys(APPS)}}, required: ["app"]}}};
}
}
