import React, {CSSProperties, FC, useState} from 'react';
import {RouteComponentProps} from "react-router";
import {feedbackToProps, IdiomFeedbackProps, idiomToProps} from "../../store/appStore";
import {connect} from "react-redux";
import {Tab, Tabs, Typography} from "@material-ui/core";
import GeneralStats from "./GeneralStats/GeneralStats";
import {IoMdStats, TiDocument, FaUsersCog, AiFillProfile} from "react-icons/all";
import './Admin.css'
import AllLogs from "./AllLogs/AllLogs";
import AllUsers from "./AllUsers/AllUsers";
import Docs from "./Docs/Docs";

interface IProps extends RouteComponentProps<any>, IdiomFeedbackProps {

}

interface TabPanelProps {
    children?: React.ReactNode,
    index: number,
    value: number
}

const TabStyle : CSSProperties = {
    color: '#3e8e41',
    outline: 'none'
}

const Admin: FC<IProps> = (props) => {

    const [tab, setTab] = useState<number>(0)

    const tabProps = (index: number) => {
        return {
            id: `scrollable-prevent-tab-${index}`,
            'aria-controls': `scrollable-prevent-tabpanel-${index}`,
        }
    }

    const changeTab = (event: React.ChangeEvent<{}>, newValue: number) => {
        setTab(newValue)
    }

    const tabPanel = (properties: TabPanelProps) => {
        const {children, value, index, ...other} = properties
        return (
            <Typography component='div' role='tabpanel' aria-labelledby={`scrollable-prevent-tab-${index}`}
                        id={`scrollable-prevent-tabpanel-${index}`} hidden={value !== index} {...other}>
                {index === 0 ? <GeneralStats /> : null}
                {index === 1 ? <AllUsers {...props}/> : null}
                {index === 2 ? <AllLogs {...props}/> : null}
                {index === 3 ? <Docs {...props}/> : null}
            </Typography>
        )
    }

    return (
        <div className='admin-wrapper'>
            <div className='center-container'>
                <span className='welcome-container'>{props.idiom.admin.welcome}</span>
                <Tabs value={tab} onChange={changeTab} variant='fullWidth' indicatorColor='primary'
                      TabIndicatorProps={{style: {backgroundColor: "black"}}}
                      textColor='primary' className='tabs-wrapper'>
                    <Tab style={TabStyle} label={props.idiom.admin.genStats}
                         icon={<IoMdStats style={{transform: 'scale(1.6)'}}/>} {...tabProps(0)}/>
                    <Tab style={TabStyle} label={props.idiom.admin.users}
                         icon={<FaUsersCog style={{transform: 'scale(1.6)'}}/>} {...tabProps(1)}/>
                    <Tab style={TabStyle} label={props.idiom.admin.logs}
                         icon={<AiFillProfile style={{transform: 'scale(1.6)'}}/>} {...tabProps(2)}/>
                    <Tab style={TabStyle} label={props.idiom.admin.documentation}
                         icon={<TiDocument style={{transform: 'scale(1.6)'}}/>} {...tabProps(3)}/>
                </Tabs>
                {tabPanel({index: 0, value: tab})}
                {tabPanel({index: 1, value: tab})}
                {tabPanel({index: 2, value: tab})}
                {tabPanel({index: 3, value: tab})}
            </div>
        </div>
    );
}

export default connect(idiomToProps, feedbackToProps)(Admin);
