import React, {CSSProperties, FC, useState} from 'react';
import {RouteComponentProps} from "react-router";
import {dispatchToProps, StoreProps, stateToProps} from "../../store/appStore";
import {connect} from "react-redux";
import {Button, Tab, Tabs, Typography} from "@material-ui/core";
import GeneralStats from "./GeneralStats/GeneralStats";
import {IoMdStats, TiDocument, FaUsersCog, AiFillProfile, BsGear, MdSentimentNeutral} from "react-icons/all";
import './Admin.css'
import AllLogs from "./AllLogs/AllLogs";
import AllUsers from "./AllUsers/AllUsers";
import SystemProperties from "./SystemProperties/SystemProperties";
import Sentiment from "./Sentiment/Sentiment";

interface IProps extends RouteComponentProps<any>, StoreProps {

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
                {index === 0 ? <GeneralStats display={tab === 0} {...props}/> : null}
                {index === 1 ? <AllUsers display={tab === 1} {...props}/> : null}
                {index === 2 ? <AllLogs display={tab === 2} {...props}/> : null}
                {index === 3 ? <SystemProperties display={tab === 3} {...props}/> : null}
                {index === 4 ? <Sentiment display={tab === 4} {...props}/> : null}
            </Typography>
        )
    }

    const openDocs = () => {
        window.open("https://geotrails.oa.r.appspot.com/swagger-ui.html","_blank")
    }

    return (
        <div className='admin-wrapper'>
            <div className='center-container'>
                <h2 className='welcome-container'>{props.idiom.admin.welcome}</h2>
                <Button onClick={openDocs} className='center-button'>{props.idiom.admin.documentation}</Button>
                <Tabs value={tab} onChange={changeTab} variant='fullWidth'
                      indicatorColor='primary' TabIndicatorProps={{style: {backgroundColor: "black"}}} centered
                      textColor='primary' className='tabs-wrapper'>
                    <Tab style={TabStyle} label={props.idiom.admin.genStats}
                         icon={<IoMdStats style={{transform: 'scale(1.6)'}}/>} {...tabProps(0)}/>
                    <Tab style={TabStyle} label={props.idiom.admin.users}
                         icon={<FaUsersCog style={{transform: 'scale(1.6)'}}/>} {...tabProps(1)}/>
                    <Tab style={TabStyle} label={props.idiom.admin.logs}
                         icon={<AiFillProfile style={{transform: 'scale(1.6)'}}/>} {...tabProps(2)}/>
                    <Tab style={TabStyle} label={props.idiom.admin.properties}
                         icon={<BsGear style={{transform: 'scale(1.6)'}}/>} {...tabProps(3)}/>
                    <Tab style={TabStyle} label={props.idiom.admin.sentiment}
                         icon={<MdSentimentNeutral style={{transform: 'scale(1.6)'}}/>} {...tabProps(4)}/>
                </Tabs>
                {tabPanel({index: 0, value: tab})}
                {tabPanel({index: 1, value: tab})}
                {tabPanel({index: 2, value: tab})}
                {tabPanel({index: 3, value: tab})}
                {tabPanel({index: 4, value: tab})}
            </div>
        </div>
    );
}

export default connect(stateToProps, dispatchToProps)(Admin);
