import React, {FC, useEffect, useState} from 'react';
import {RouteComponentProps} from "react-router";
import {dispatchToProps, idiomToProps, StoreProps} from "../../../store/appStore";
import {connect} from "react-redux";
import './GeneralStats.css'
import {GoDatabase, IoMdPower, IoMdStats, MdStorage} from "react-icons/all";
import {Avatar} from "@material-ui/core";
import Datastore from "./Datastore/Datastore";
import Graphs from "./Graphs/Graphs";
import Stats from "./Stats/Stats";

interface IProps extends RouteComponentProps<any>, StoreProps {
    display: boolean
}

const appEngine : string[] = ['GAE_MEM', 'GAE_CPU', 'GAE_BILL', 'GAE_INST', 'GAE_IN', 'GAE_OUT']
const cloudStorage : string[] = ['GCS_OBJ_COUNT', 'GCS_TOT_BYTES']

const GeneralStats: FC<IProps> = (props: IProps) => {

    const [set, setSet] = useState<number>(-1)
    const [display, setDisplay] = useState<boolean>(props.display)

    useEffect(() => {
        setDisplay(props.display)
    }, [props.display])

    const swapComponent = (index: number) => {
        setSet(index)
    }

    return (
        <div className='gen-stats-wrapper'>
            <div className='panel-wrapper'>
                <div className='panel-type-wrapper'>
                    <Avatar onClick={() => swapComponent(-1)} className='panel-avatar-wrapper'><IoMdStats/></Avatar>
                    <p className='stats-text-wrapper'>{props.idiom.genStats.stats}</p>
                </div>
                <div className='panel-type-wrapper'>
                    <Avatar onClick={() => swapComponent(0)} className='panel-avatar-wrapper'><GoDatabase/></Avatar>
                    <p className='stats-text-wrapper'>Google Cloud Datastore</p>
                </div>
                <div className='panel-type-wrapper'>
                    <Avatar onClick={() => swapComponent(1)} className='panel-avatar-wrapper'><IoMdPower/></Avatar>
                    <p className='stats-text-wrapper'>Google Cloud App Engine</p>
                </div>
                <div className='panel-type-wrapper'>
                    <Avatar onClick={() => swapComponent(2)} className='panel-avatar-wrapper'><MdStorage/></Avatar>
                    <p className='stats-text-wrapper'>Google Cloud Storage</p>
                </div>
            </div>
            <div className='display-wrapper'>
                {set === -1 ?
                    <Stats display={display && set === -1} {...props}/>
                    : set === 0 ?
                    <Datastore selected={set === 0} {...props}/>
                    : set === 1 ?
                        <Graphs defValue={'GAE'} values={props.idiom.graphs.appEngine} queries={appEngine} selected={set === 1} {...props}/>
                        : <Graphs defValue={'GCS'} values={props.idiom.graphs.cloudStorage} queries={cloudStorage} selected={set === 2} {...props}/>
                }
            </div>
        </div>
    )
}

export default connect(idiomToProps, dispatchToProps)(GeneralStats);
